package dpb.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dpb.ai.dragon.FinalRoar;
import dpb.island.FireTrail;
import dpb.island.Garden;
import dpb.island.IslandService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

/**
 * Comandos de Dragon Prime Battle. {@code /dpb}: solo lo necesario para probar la pelea (saltar fases, raids y
 * oleadas, provocar ataques y reiniciar); {@code /dpb help} lo explica. {@code /dpbhook} es interno: lo usan las funciones
 * para pedirle cosas al mod (cambios de la isla, crear el dragon, The Final Roar, estelas de fuego) y no sale en la ayuda.
 */
public final class DpbCommand {
    private DpbCommand() {}

    /** Funciones de dke:force/ que no son ataques (tienen su propio comando). */
    private static final Set<String> NOT_ATTACKS = Set.of("stop", "end_reset", "raid_skip", "roar_skip", "wave_skip", "summon_intro", "summon_pearls",
            "ws_crystals", "ws_last", "ws_rest", "test_r13", "free_dragon", "monologue", "regen_tnt",
            "raid_clear", "mono_dragon", "roar_go", "ws_boom");   // DPB mod 1.0.26: auxiliares de los skips

    private static final SuggestionProvider<CommandSourceStack> ATTACKS = (c, b) -> SharedSuggestionProvider.suggest(attacks(c.getSource().getServer()), b);

    public static void register(CommandDispatcher<CommandSourceStack> d, net.minecraft.commands.CommandBuildContext ctx) {
        d.register(Commands.literal("dpb").requires(s -> s.hasPermission(2))
                .executes(c -> HelpBook.show(c.getSource(), attacks(c.getSource().getServer())))
                .then(Commands.literal("help").executes(c -> HelpBook.show(c.getSource(), attacks(c.getSource().getServer()))))
                .then(Commands.literal("attack").then(Commands.argument("name", StringArgumentType.greedyString()).suggests(ATTACKS)
                        .executes(c -> fn(c, "force/" + StringArgumentType.getString(c, "name")))))
                .then(Commands.literal("skip")
                        .then(Commands.literal("wave").executes(c -> fn(c, "force/wave_skip")))
                        .then(Commands.literal("raid").executes(c -> fn(c, "force/raid_skip")))
                        .then(Commands.literal("towers").executes(c -> fn(c, "force/ws_crystals")))
                        .then(Commands.literal("chaos").executes(c -> fn(c, "force/free_dragon")))
                        .then(Commands.literal("monologue").executes(c -> fn(c, "force/monologue")))
                        .then(Commands.literal("prime").executes(c -> fn(c, "p2/skip")))
                        .then(Commands.literal("roar").executes(c -> fn(c, "force/roar_skip"))))
                // DPB mod 1.0.53: /dpb goto <fase>|stop: salta etapa a etapa hasta la fase (SkipTo)
                .then(Commands.literal("goto").then(Commands.argument("phase", StringArgumentType.word())
                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(SkipTo.TARGETS.stream(), java.util.stream.Stream.of("stop")), b))
                        .executes(c -> SkipTo.start(c.getSource(), StringArgumentType.getString(c, "phase")))))
                .then(Commands.literal("summon").executes(c -> fn(c, "force/summon_intro")))
                .then(Commands.literal("stop").executes(c -> fn(c, "force/stop")))
                .then(Commands.literal("test")
                        .then(Commands.literal("on").executes(c -> fn(c, "test/on")))
                        .then(Commands.literal("off").executes(c -> fn(c, "test/off"))))
                .then(Commands.literal("reset").executes(c -> fn(c, "force/end_reset"))
                        .then(Commands.literal("island").executes(c -> { IslandService.reset(IslandService.end(c.getSource().getServer())); return 1; }))));

        // interno (funciones -> Java)
        d.register(Commands.literal("dpbhook").requires(s -> s.hasPermission(2))
                .then(Commands.literal("island")
                        .then(Commands.literal("green").executes(c -> { Garden.start(end(c), Garden.Mode.GREEN, false); return 1; }))
                        // DPB mod 1.0.2g: /dpbhook island green_fast: el jardin vuelve deprisa (durante la muerte del dragon, sin que se note)
                        .then(Commands.literal("green_fast").executes(c -> { Garden.startFast(end(c)); return 1; }))
                        // DPB mod 1.0.2g: /dpbhook island wreck: las torres quedan totalmente destrozadas (dragon muerto)
                        .then(Commands.literal("wreck").executes(c -> { dpb.island.Pillars.wreckAll(end(c)); return 1; }))
                        // DPB mod 1.0.43: /dpbhook island cages: rehace las jaulas de barrotes de las torres (Pillars.fixCages) / ejecutor: f1/init, f1/regen_one
                        .then(Commands.literal("cages").executes(c -> dpb.island.Pillars.fixCages(end(c))))
                        // DPB mod 1.0.27: grieta grande / borde que cae (Final Roar) / ejecutor: servidor / forzar: /dpbhook island greatcrack|edgefall
                        .then(Commands.literal("greatcrack").executes(c -> { dpb.island.IslandBreak.greatCrack(end(c), end(c).random, 0.5f); return 1; }))
                        .then(Commands.literal("edgefall").executes(c -> dpb.island.IslandBreak.edgeStart(end(c), end(c).random, 0.5f) ? 1 : 0))
                        .then(Commands.literal("barren").executes(c -> { Garden.start(end(c), Garden.Mode.BARREN, false); return 1; }))
                        .then(Commands.literal("sof").executes(c -> { Garden.setOfFools(end(c)); return 1; }))
                        // DPB mod 1.0.4: /dpbhook island heal: rellena de end stone los hoyos y escalones de la isla arrasada (Garden.healStart)
                        .then(Commands.literal("heal").executes(c -> { Garden.healStart(); return 1; }))
                        .then(Commands.literal("bloom").executes(c -> { dpb.island.TowerBloom.start(end(c)); return 1; }))
                        .then(Commands.literal("damage").then(Commands.argument("level", IntegerArgumentType.integer(1, 7))
                                .executes(c -> { Garden.damage(end(c), IntegerArgumentType.getInteger(c, "level")); return 1; })))
                        .then(Commands.literal("reset").executes(c -> { IslandService.reset(end(c)); return 1; })))
                .then(Commands.literal("summon").executes(c -> { IslandService.summon(end(c)); return 1; }))
                // DPB mod 1.0.70: /dpbhook ebq axe|slash|throw: QTE de ENDER BLADE en Java (dpb.qte.EnderBladeQte; ejecutor: el hacha) / forzar: /dpb attack ender
                .then(Commands.literal("ebq")
                        .then(Commands.literal("axe").executes(c -> dpb.qte.EnderBladeQte.axe(c.getSource().getEntity())))
                        .then(Commands.literal("slash").executes(c -> dpb.qte.EnderBladeQte.slash(c.getSource().getEntity())))
                        .then(Commands.literal("throw").executes(c -> dpb.qte.EnderBladeQte.throwAxe(c.getSource().getEntity()))))
                // DPB mod 1.0.45: + rain|tornado|axe|support (RANDOM RAIN, TORNADO HOLD, BUMERANXE, LITTLE SUPPORT)
                // DPB mod 1.0.20: /dpbhook chest eye|feye|laser|spikes (1.0.21: swords -> spikes): el cofre de ender de la raid ataca ya (dpb.island.RaidChest.force; 0 si no hay cofre o esta invocando)
                .then(Commands.literal("chest").then(Commands.argument("attack", StringArgumentType.word())
                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new String[]{"eye", "feye", "laser", "spikes", "rain", "tornado", "axe", "support"}, b))
                        .executes(c -> dpb.island.RaidChest.force(end(c), StringArgumentType.getString(c, "attack")))))
                // DPB mod 1.0.2g: /dpbhook endeyes <entidades>: los item_display pasan a ser ojos de End Remastered (uno distinto
                // cada uno); sin ese mod, ojo de ender
                .then(Commands.literal("endeyes").then(Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.entities())
                        .executes(c -> endEyes(net.minecraft.commands.arguments.EntityArgument.getEntities(c, "targets")))))
                // DPB mod 1.0.4: /dpbhook nofight: quita el dragon que no salio de la invocacion (el de vanilla la primera vez) y deja el
                // combate como ganado para que vanilla no lo vuelva a sacar: la pelea empieza solo con las 4 perlas
                .then(Commands.literal("nofight").executes(c -> { dpb.island.IslandService.noFight(c.getSource().getServer().getLevel(net.minecraft.world.level.Level.END)); return 1; }))
                // DPB mod 1.0.6: /dpbhook blackhole: un tick del agujero negro (ejecutor: nucleo tornado_core, edad = su tornado_t)
                .then(Commands.literal("blackhole").executes(c -> {
                    var en = c.getSource().getEntity();
                    if (en == null) return 0;
                    dpb.ai.dragon.BlackHole.tick(c.getSource().getLevel(), en, dpb.core.Scores.get(en, "tornado_t", 1));
                    return 1;
                }))
                // DPB mod 1.0.6: /dpbhook tempblock <pos> <bloque> <ticks> | clear (magma/lava temporal de ruedas y discos)
                .then(Commands.literal("tempblock")
                        .then(Commands.literal("clear").executes(c -> { dpb.island.TempBlocks.restoreAll(end(c)); return 1; }))
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .then(Commands.argument("block", net.minecraft.commands.arguments.blocks.BlockStateArgument.block(ctx))
                                        .then(Commands.argument("ticks", IntegerArgumentType.integer(1, 12000)).executes(c ->
                                                dpb.island.TempBlocks.put(c.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(c, "pos"),
                                                        net.minecraft.commands.arguments.blocks.BlockStateArgument.getBlock(c, "block").getState(),
                                                        IntegerArgumentType.getInteger(c, "ticks")) ? 1 : 0)))))
                // DPB mod 1.0.8: /dpbhook pillarhit <radio> <dano>: pilar de luz en la posicion del ejecutor: quien este dentro (columna)
                // recibe el dano y sale despedido hacia fuera del pilar, como los pilares de The Final Roar
                .then(Commands.literal("pillarhit").then(Commands.argument("radius", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.2f, 8f))
                        .then(Commands.argument("damage", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0f, 100f)).executes(c -> {
                            var lv = c.getSource().getLevel();
                            var at = c.getSource().getPosition();
                            float r = com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "radius"), dmg = com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "damage");
                            int n = 0;
                            for (net.minecraft.server.level.ServerPlayer p : lv.players()) {
                                if (p.isSpectator() || p.isCreative() || p.invulnerableTime > 0) continue;
                                double dx = p.getX() - at.x, dz = p.getZ() - at.z, dl = Math.sqrt(dx * dx + dz * dz);
                                if (dl > r) continue;
                                if (!p.hurt(lv.damageSources().magic(), dmg)) continue;
                                if (dl < 0.05) { dx = p.getX(); dz = p.getZ(); dl = Math.max(0.05, Math.sqrt(dx * dx + dz * dz)); }
                                p.setDeltaMovement(dx / dl * 1.5, 0.5, dz / dl * 1.5);
                                p.hurtMarked = true;
                                n++;
                            }
                            return n;
                        }))))
                // DPB mod 1.0.22: /dpbhook dodge: onda de viento del DODGE (dpb.ai.dragon.DragonBrain.dodgeFx); ejecutor: dragon
                .then(Commands.literal("dodge").executes(c ->
                        c.getSource().getEntity() instanceof EnderDragon dragon ? dpb.ai.dragon.DragonBrain.dodgeFx(dragon) : 0))
                // DPB mod 1.0.32: /dpbhook uiblades: vuelo curvo de las espadas de UGLY IMPACT (dpb.ai.dragon.UglyBlades) / ejecutor:
                // marcador dke.ui.c con su giro (ui/wait) / forzar: /dpb attack ugly_impact
                // DPB mod 1.0.35: /dpbhook tower broken|charge|regen (en la posicion del ejecutor) | eye <entidad> | key <entidad> <0|1> | shot <vel> <dano> <gravedad>
                // (desde la posicion hacia el giro del ejecutor) | clear: VFX y flechas de las torres (dpb.island.TowerFx)
                .then(Commands.literal("tower")
                        .then(Commands.literal("broken").executes(c -> dpb.island.TowerFx.broken(c.getSource().getLevel(), c.getSource().getPosition())))
                        .then(Commands.literal("charge").executes(c -> dpb.island.TowerFx.charge(c.getSource().getLevel(), c.getSource().getPosition())))
                        .then(Commands.literal("regen").executes(c -> dpb.island.TowerFx.regen(c.getSource().getLevel(), c.getSource().getPosition())))
                        .then(Commands.literal("clear").executes(c -> dpb.island.TowerFx.clearShots(c.getSource().getLevel())))
                        .then(Commands.literal("eye").then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                                .executes(c -> dpb.island.TowerFx.eye(c.getSource().getLevel(), net.minecraft.commands.arguments.EntityArgument.getEntity(c, "target")))))
                        .then(Commands.literal("key").then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                                .then(Commands.argument("kind", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 1))
                                .executes(c -> dpb.island.TowerFx.key(c.getSource().getLevel(), net.minecraft.commands.arguments.EntityArgument.getEntity(c, "target"),
                                        com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "kind"))))))
                        .then(Commands.literal("shot").then(Commands.argument("speed", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.05f, 8))
                                .then(Commands.argument("dmg", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0, 100))
                                .then(Commands.argument("grav", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0, 1)).executes(c -> {
                                    var rot = c.getSource().getRotation();
                                    return dpb.island.TowerFx.shot(c.getSource().getLevel(), c.getSource().getPosition(), net.minecraft.world.phys.Vec3.directionFromRotation(rot.x, rot.y),
                                            com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "speed"), com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "dmg"),
                                            com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "grav"));
                                })))))
                        // DPB mod 1.0.51: /dpbhook tower skull <vel>: calavera wither propia que atraviesa bloques (island.TowerFx.skull) /
                        // ejecutor: el que dispara, en la boca y con su giro / forzar: /dpb attack cp/a14
                        .then(Commands.literal("skull").then(Commands.argument("speed", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.05f, 8)).executes(c -> {
                            var rot = c.getSource().getRotation();
                            return dpb.island.TowerFx.skull(c.getSource().getLevel(), c.getSource().getPosition(), net.minecraft.world.phys.Vec3.directionFromRotation(rot.x, rot.y),
                                    com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "speed"));
                        }))))
                // DPB mod 1.0.40: /dpbhook cpx <slam|meteors|rods|servants|bounce|sonic|igloo|stop>: ataques 26-32 de la Chaos Prison (Java
                // dpb.ai.dragon.PrisonAttacks) / ejecutor: cpn/a26..a32 / forzar: /dpb attack cp/a26
                .then(Commands.literal("cpx").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(java.util.Arrays.stream(dpb.ai.dragon.PrisonAttacks.NAMES), java.util.stream.Stream.of("stop")), sb))
                        .executes(c -> {
                            var l = c.getSource().getServer().getLevel(net.minecraft.world.level.Level.END);
                            if (l == null) return 0;
                            String n = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
                            if (n.equals("stop")) { dpb.ai.dragon.PrisonAttacks.clear(l); return 1; }
                            return dpb.ai.dragon.PrisonAttacks.start(l, n);
                        })))
                .then(Commands.literal("uiblades").executes(c -> dpb.ai.dragon.UglyBlades.launch(c.getSource())))
                // DPB mod 1.0.36: /dpbhook bouncing bi|tri|stop: BILINEAR / TRILINEAR BOUNCING en Java (dpb.ai.dragon.Bouncing) /
                // ejecutor: p2/sq_pick (dragon), force/*_bouncing, p2/sq_reset / forzar: /dpb attack bilinear_bouncing
                .then(Commands.literal("bouncing")
                        .then(Commands.literal("bi").executes(c -> dpb.ai.dragon.Bouncing.start(c.getSource(), false)))
                        .then(Commands.literal("tri").executes(c -> dpb.ai.dragon.Bouncing.start(c.getSource(), true)))
                        .then(Commands.literal("stop").executes(c -> dpb.ai.dragon.Bouncing.stop(c.getSource()))))
                .then(Commands.literal("enderbite").executes(c ->
                        c.getSource().getEntity() instanceof EnderDragon dragon && dpb.ai.dragon.EnderBite.begin(dragon) ? 1 : 0))
                // DPB mod 1.0.17: /dpbhook deathstrike warn|fire|step|clear: rutas de los 2 lasers (dpb.ai.dragon.DeathRoutes);
                // step: la posicion es el origen del haz; devuelve 0 al acabar la ruta
                .then(Commands.literal("deathstrike")
                        .then(Commands.literal("warn").executes(c -> dpb.ai.dragon.DeathRoutes.warn(end(c))))
                        // DPB mod 1.0.30: /dpbhook deathstrike figure <0-11>: figura de la proxima pasada (prueba)
                        .then(Commands.literal("figure").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 11))
                                .executes(c -> dpb.ai.dragon.DeathRoutes.force(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n")))))
                        .then(Commands.literal("fire").executes(c -> dpb.ai.dragon.DeathRoutes.fire(end(c))))
                        .then(Commands.literal("step").executes(c -> dpb.ai.dragon.DeathRoutes.step(end(c), c.getSource().getPosition())))
                        .then(Commands.literal("clear").executes(c -> dpb.ai.dragon.DeathRoutes.clear(end(c)))))
                // DPB mod 1.0.16: /dpbhook megadive: MEGADIVE (id 38, dpb.ai.dragon.MegaDive); ejecutor: dragon
                .then(Commands.literal("megadive").executes(c ->
                        c.getSource().getEntity() instanceof EnderDragon dragon && dpb.ai.dragon.MegaDive.begin(dragon) ? 1 : 0))
                .then(Commands.literal("roar").executes(c -> {
                    if (!(c.getSource().getEntity() instanceof EnderDragon dragon)) return 0;
                    FinalRoar.begin(dragon);
                    return 1;
                }))
                // DPB mod 1.0.39: /dpbhook dragonstart: inicio del dragon (DragonTick.start: tags, dke.phase 1, perch_raise) / ejecutor: dragon /
                // forzar: /execute as @n[type=ender_dragon] run dpbhook dragonstart
                // DPB mod 1.0.44: /dpbhook cpdeath start|stop: muerte vanilla del dragon de Chaos Prison (antes del huevo): los clientes
                // ponen dragonDeathTime 1..200 (disolucion y rayos) / ejecutor: el dragon (compat/egg_drop) / forzar: /execute as
                // @e[type=ender_dragon,limit=1] run dpbhook cpdeath start
                .then(Commands.literal("cpdeath").then(Commands.argument("op", StringArgumentType.word()).suggests((c, sb) -> SharedSuggestionProvider.suggest(List.of("start", "stop"), sb)).executes(c -> {
                    boolean on = StringArgumentType.getString(c, "op").equals("start");
                    net.minecraft.world.entity.Entity e = c.getSource().getEntity();
                    if (on && !(e instanceof EnderDragon)) return 0;
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayersInDimension(c.getSource().getLevel(), new dpb.vfx.VfxPayload(dpb.vfx.VfxPayload.CPDEATH,
                            on ? e.getId() : -1, 0, 0, 0, 0, 0, 0, 0, 0, 0, on ? 1 : 0, 0));
                    return 1;
                })))
                .then(Commands.literal("dragonstart").executes(c -> {
                    if (!(c.getSource().getEntity() instanceof EnderDragon dg) || !(dg.level() instanceof net.minecraft.server.level.ServerLevel l)) return 0;
                    dpb.ai.dragon.DragonTick.start(c.getSource().getServer(), l, dg);
                    return 1;
                }))
                // DPB mod 1.0.37: /dpbhook ignite <ticks>: prende al ejecutor (sirve con jugadores, a diferencia de data merge) / ejecutor: la
                // entidad / forzar: /execute as @p run dpbhook ignite 120
                .then(Commands.literal("ignite").then(Commands.argument("ticks", IntegerArgumentType.integer(1, 600)).executes(c -> {
                    if (c.getSource().getEntity() == null) return 0;
                    c.getSource().getEntity().igniteForTicks(IntegerArgumentType.getInteger(c, "ticks"));
                    return 1;
                })))
                // DPB mod 1.0.69: /dpbhook dget <health|phase|y|silent> [escala]: devuelve floor(valor * escala) del ejecutor sin
                // pasar por NBT (data get entity serializa la entidad entera; el dragon lo hacia ~30 veces por tick). Igual que
                // data get: falla si el ejecutor no tiene ese dato. phase = id de DragonPhase (solo dragon), silent = 1/0 /
                // ejecutor: la entidad / forzar: /execute as @n[type=ender_dragon] run dpbhook dget health
                .then(Commands.literal("dget").then(Commands.argument("what", StringArgumentType.word())
                        .suggests((c, sb) -> SharedSuggestionProvider.suggest(List.of("health", "phase", "y", "silent"), sb))
                        .executes(c -> dget(c, 1.0))
                        .then(Commands.argument("scale", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg())
                                .executes(c -> dget(c, com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "scale"))))))
                // DPB mod 1.0.69: /dpbhook dset <invul|silent|phase|noai|nogravity> <n>: lo mismo que data modify entity @s <campo>
                // set value <n> sin leer ni reescribir el NBT entero (se hacia varias veces por tick). phase = DragonPhase (solo dragon) /
                // ejecutor: la entidad / forzar: /execute as @n[type=ender_dragon] run dpbhook dset invul 1
                .then(Commands.literal("dset").then(Commands.argument("what", StringArgumentType.word())
                        .suggests((c, sb) -> SharedSuggestionProvider.suggest(List.of("invul", "silent", "phase", "noai", "nogravity"), sb))
                        .then(Commands.argument("v", IntegerArgumentType.integer(0, 99)).executes(DpbCommand::dset))))
                .then(Commands.literal("fire").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(1, 200)).executes(c -> {
                            FireTrail.put(c.getSource().getLevel(), BlockPosArgument.getBlockPos(c, "pos"), IntegerArgumentType.getInteger(c, "ticks"));
                            return 1;
                        })))));
    }

    private static net.minecraft.server.level.ServerLevel end(CommandContext<CommandSourceStack> c) {
        return IslandService.end(c.getSource().getServer());
    }

    private static final com.mojang.brigadier.exceptions.SimpleCommandExceptionType NO_DATA =
            new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(Component.literal("dget: el ejecutor no tiene ese dato"));

    /** DPB mod 1.0.69: valor de /dpbhook dget (como data get entity: floor(valor * escala)) / ejecutor: la entidad / forzar: ver dget. */
    private static int dget(CommandContext<CommandSourceStack> c, double scale) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        net.minecraft.world.entity.Entity e = c.getSource().getEntity();
        double v = switch (StringArgumentType.getString(c, "what")) {
            case "health" -> e instanceof net.minecraft.world.entity.LivingEntity le ? le.getHealth() : Double.NaN;
            case "phase" -> e instanceof EnderDragon dg ? dg.getPhaseManager().getCurrentPhase().getPhase().getId() : Double.NaN;
            case "y" -> e != null ? e.getY() : Double.NaN;
            case "silent" -> e != null ? (e.isSilent() ? 1 : 0) : Double.NaN;
            default -> Double.NaN;
        };
        if (Double.isNaN(v)) throw NO_DATA.create();
        return net.minecraft.util.Mth.floor(v * scale);
    }

    /** DPB mod 1.0.69: cambia un campo del ejecutor como data modify (ver /dpbhook dset) / ejecutor: la entidad / forzar: ver dset. */
    private static int dset(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        net.minecraft.world.entity.Entity e = c.getSource().getEntity();
        int v = IntegerArgumentType.getInteger(c, "v");
        if (e == null || e instanceof net.minecraft.world.entity.player.Player) throw NO_DATA.create();
        switch (StringArgumentType.getString(c, "what")) {
            case "invul" -> e.setInvulnerable(v != 0);
            case "silent" -> e.setSilent(v != 0);
            case "nogravity" -> e.setNoGravity(v != 0);
            case "noai" -> { if (e instanceof net.minecraft.world.entity.Mob m) m.setNoAi(v != 0); else throw NO_DATA.create(); }
            case "phase" -> {
                if (!(e instanceof EnderDragon dg)) throw NO_DATA.create();
                dg.getPhaseManager().setPhase(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.getById(v));
            }
            default -> throw NO_DATA.create();
        }
        return 1;
    }

    /** Ejecuta dke:<path> como lo haria /function. */
    private static int fn(CommandContext<CommandSourceStack> c, String path) {
        CommandSourceStack src = c.getSource();
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("dke", path);
        if (src.getServer().getFunctions().get(id).isEmpty()) {
            src.sendFailure(Component.literal("No existe " + id + " (mira /dpb help)"));
            return 0;
        }
        src.getServer().getCommands().performPrefixedCommand(src, "function " + id);
        return 1;
    }

    /** Ataques que se pueden provocar: dke:force/* menos los que no son ataques. */
    static List<String> attacks(MinecraftServer server) {
        return StreamSupport.stream(server.getFunctions().getFunctionNames().spliterator(), false)
                .filter(id -> id.getNamespace().equals("dke") && id.getPath().startsWith("force/"))
                .map(id -> id.getPath().substring(6))
                .filter(n -> !NOT_ATTACKS.contains(n))
                .sorted().toList();
    }

    /** 1.0.2g: ojos de End Remastered (endrem) que existan en el juego. */
    private static final String[] END_EYES = {"black_eye", "cold_eye", "corrupted_eye", "cursed_eye", "evil_eye", "exotic_eye", "guardian_eye",
            "lost_eye", "magical_eye", "nether_eye", "old_eye", "rogue_eye", "undead_eye", "wither_eye", "witch_eye", "cryptic_eye"};

    /** 1.0.2g: pone en cada item_display un ojo de End Remastered distinto (o el ojo de ender si no esta el mod). */
    private static int endEyes(java.util.Collection<? extends net.minecraft.world.entity.Entity> ents) {
        List<net.minecraft.world.item.Item> eyes = new java.util.ArrayList<>();
        for (String id : END_EYES) {
            var rl = ResourceLocation.fromNamespaceAndPath("endrem", id);
            if (net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(rl)) eyes.add(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(rl));
        }
        if (eyes.isEmpty()) eyes.add(net.minecraft.world.item.Items.ENDER_EYE);
        java.util.Collections.shuffle(eyes);
        int n = 0;
        for (var e : ents) {
            if (!(e instanceof net.minecraft.world.entity.Display.ItemDisplay d)) continue;
            d.getSlot(0).set(new net.minecraft.world.item.ItemStack(eyes.get(n % eyes.size())));
            n++;
        }
        return n;
    }
}
