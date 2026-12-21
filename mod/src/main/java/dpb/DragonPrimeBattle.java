package dpb;

import dpb.ai.blaze.BlazeAiCommand;
import dpb.ai.blaze.BlazeFlight;
import dpb.ai.dragon.DragonBrain;
import dpb.ai.dragon.FinalRoar;
import dpb.command.DpbCommand;
import dpb.core.Dpb;
import dpb.island.ArenaGuard;
import dpb.island.FireTrail;
import dpb.island.Garden;
import dpb.vfx.VfxCommand;
import dpb.vfx.VfxPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * DRAGON PRIME BATTLE: un solo mod con toda la pelea del Ender Dragon.
 * <pre>
 *  dpb.core      constantes y puente con el scoreboard de las funciones
 *  dpb.command   /dpb (pruebas) y /dpbhook (interno, para las funciones)
 *  dpb.ai        IA de vuelo: dragon (DragonBrain) y jefes blaze (BlazeFlight, /dpbai)
 *  dpb.vfx       efectos visuales propios (/dpbvfx, render en el cliente)
 *  dpb.island    pilares, portal central, llegada al End, la isla jardin y su proteccion
 *  dpb.block     Dragon Blood (fluido de las grietas) y su cubo
 *  dpb.mixin     enganches con el codigo de vanilla
 *  data/dke...   las funciones (Set of Fools, Chaos Prison, Prime, musica, monologos, raid, barras): va dentro del .jar
 * </pre>
 */
@Mod(Dpb.MODID)
public final class DragonPrimeBattle {
    public DragonPrimeBattle(IEventBus modBus) {
        modBus.addListener(DragonPrimeBattle::onPayloads);
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onCommands);
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onEntityTick);
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onDamage);
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onDeath);
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onLeave);
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onJoin);
        NeoForge.EVENT_BUS.addListener(dpb.island.RaidChest::onJoin);   // 1.0.13
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onServerTick);
        NeoForge.EVENT_BUS.addListener(dpb.qte.EnderBladeQte::onInteract);   // DPB mod 1.0.70: clic derecho al hacha de ENDER BLADE
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onNaturalSpawn);
        NeoForge.EVENT_BUS.addListener(DragonPrimeBattle::onEffect);
        NeoForge.EVENT_BUS.addListener(dpb.ai.dragon.FinalRoar::onFall);   // 1.0.2g: sin dano de caida tras el empujon del Final Roar
        dpb.block.DpbFluids.TYPES.register(modBus);   // 1.0.2g: lava morada como fluido
        dpb.block.DpbFluids.FLUIDS.register(modBus);
        dpb.block.DpbBlocks.BLOCKS.register(modBus);
        dpb.block.DpbBlocks.ITEMS.register(modBus);   // 1.0.15: cubo de Dragon Blood
        modBus.addListener(dpb.block.DpbBlocks::creative);
        modBus.addListener(dpb.block.DpbFluids::setup);
        ArenaGuard.register();
        if (FMLEnvironment.dist.isClient()) { dpb.vfx.client.ClientHub.init(); dpb.vfx.client.ClientVfx.init();   // DPB mod 1.0.25: ClientHub = repartidor unico de eventos de cliente
            dpb.vfx.client.MusicLoops.init(); dpb.vfx.client.EndAtmosphere.init(); dpb.vfx.client.GardenMusic.init(); dpb.vfx.client.DragonSkins.init(modBus); dpb.vfx.client.Cinema.init(); dpb.vfx.client.Intro.init(); dpb.vfx.client.DeathCine.init(); dpb.vfx.client.RoarFx.init(); dpb.vfx.client.Debris.init(); dpb.vfx.client.IsleFall.init(); dpb.vfx.client.ClientFluids.init(modBus); dpb.vfx.client.LavaGlow.init(); dpb.vfx.client.QteHud.init(); }   // DPB mod 1.0.31: QteHud = QTE propio
    }

    // ============================================================================================ comandos y red

    private static void onCommands(RegisterCommandsEvent e) {
        DpbCommand.register(e.getDispatcher(), e.getBuildContext());
        BlazeAiCommand.register(e.getDispatcher());
        VfxCommand.register(e.getDispatcher());
        dpb.qte.QteCommand.register(e.getDispatcher());   // DPB mod 1.0.31: /dpbqte
    }

    // DPB mod 1.0.25: paquetes de VFX (solo al cliente); cada uno despierta el repartidor ClientHub / ejecutor: carga del mod / forzar: /dpbvfx
    private static void onPayloads(RegisterPayloadHandlersEvent e) {
        e.registrar("1").optional().playToClient(VfxPayload.TYPE, VfxPayload.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> { dpb.vfx.client.ClientHub.ping(); dpb.vfx.client.ClientVfx.handle(p); }))
                .playToClient(dpb.vfx.DebrisPayload.TYPE, dpb.vfx.DebrisPayload.CODEC,   // 1.0.18: trozos de bloque
                        (p, c) -> c.enqueueWork(() -> { dpb.vfx.client.ClientHub.ping(); dpb.vfx.client.ClientVfx.debris(p); }))
                .playToClient(dpb.vfx.IsleFallPayload.TYPE, dpb.vfx.IsleFallPayload.CODEC,   // DPB mod 1.0.27: bordes de la isla que caen
                        (p, c) -> c.enqueueWork(() -> { dpb.vfx.client.ClientHub.ping(); dpb.vfx.client.ClientVfx.isleFall(p); }))
                .playToClient(dpb.vfx.ShapePayload.TYPE, dpb.vfx.ShapePayload.CODEC,   // DPB mod 1.0.24: figuras de VFX (/dpbvfx shape)
                        (p, c) -> c.enqueueWork(() -> { dpb.vfx.client.ClientHub.ping(); dpb.vfx.client.ClientVfx.shape(p); }))
                .playToClient(dpb.vfx.RoutePayload.TYPE, dpb.vfx.RoutePayload.CODEC,   // 1.0.17: rutas del DEATHSTRIKE
                        (p, ctx) -> ctx.enqueueWork(() -> { dpb.vfx.client.ClientHub.ping(); dpb.vfx.client.ClientVfx.route(p); }))
                .playToServer(dpb.vfx.SkipPayload.TYPE, dpb.vfx.SkipPayload.CODEC,   // DPB mod 1.0.28: el jugador pide saltar la cinematica
                        (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof net.minecraft.server.level.ServerPlayer sp) dpb.vfx.CineSkip.request(sp); }))
                .playToClient(dpb.qte.QtePayload.TYPE, dpb.qte.QtePayload.CODEC,   // DPB mod 1.0.31: estado del QTE propio
                        (p, ctx) -> ctx.enqueueWork(() -> { dpb.vfx.client.ClientHub.ping(); dpb.vfx.client.QteHud.handle(p); }))
                .playToServer(dpb.qte.QteKeyPayload.TYPE, dpb.qte.QteKeyPayload.CODEC,   // DPB mod 1.0.31: teclas del QTE
                        (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof net.minecraft.server.level.ServerPlayer sp) dpb.qte.Qte.input(sp, p.down(), p.pressed()); }));
    }

    // ============================================================================================ IA

    // DPB mod 1.0.25: IA del dragon y de Chimera Blaze; sale enseguida con cualquier otra entidad / ejecutor: servidor, cada entidad / forzar: /dpb summon
    private static void onEntityTick(EntityTickEvent.Post e) {
        Entity ent = e.getEntity();
        if (!(ent instanceof EnderDragon) && !(ent instanceof Blaze)) return;   // DPB mod 1.0.25: primero el tipo (corre por cada entidad de todos los mundos)
        if (ent.level().isClientSide() || !ent.isAlive()) return;
        if (ent instanceof Blaze b && b.getTags().contains(BlazeFlight.TAG_BOSS)) BlazeFlight.tick(b);
        else if (ent instanceof EnderDragon d) {
            if (FinalRoar.active(d)) { FinalRoar.tick(d); return; }
            if (DragonBrain.controls(d)) DragonBrain.safety(d);
            DragonBrain.postTick(d);
        }
    }

    private static void onDamage(LivingIncomingDamageEvent e) {
        // DPB mod 1.0.31: QTE con la opcion protect: sin dano salvo /kill y el vacio / ejecutor: servidor / forzar: /dpbqte play @s hold space 100 0 dke:none dke:none protect
        if (dpb.qte.Qte.protects(e.getEntity()) && !e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { e.setCanceled(true); return; }
        // THE FINAL ROAR: solo el golpe cuerpo a cuerpo de un jugador, con el dragon suspendido, lo mata
        if (e.getEntity() instanceof EnderDragon d && FinalRoar.active(d)) {
            if (FinalRoar.allowDamage(d, e.getSource())) e.setAmount(100000f);
            else e.setCanceled(true);
            return;
        }
        var tags = e.getEntity().getTags();
        // Chimera Blaze puede ir bajo tierra: sin asfixia
        if (tags.contains(BlazeFlight.TAG_BOSS) && e.getSource().is(DamageTypes.IN_WALL)) e.setCanceled(true);
        // RAID: el sonic boom del warden de la oleada 5 (tag dke.rbw) hace la mitad de dano
        if (e.getSource().is(DamageTypes.SONIC_BOOM) && e.getSource().getEntity() != null
                && e.getSource().getEntity().getTags().contains("dke.rbw")) e.setAmount(e.getAmount() * 0.5f);
    }

    /** Al aparecer: item_display de las funciones con interpolacion; creepers de efecto (Fuse 0, el creeper mutante de la gravedad) invisibles. */
    private static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide()) return;
        // 1.0.16: las cargas que escupe el dragon son atomos (Fx.ATOM): las suyas de vanilla y las igneas de Chaos Prison (dke.atom)
        if (e.getLevel().dimension() == Level.END && e.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile pr
                && (pr instanceof net.minecraft.world.entity.projectile.DragonFireball || pr.getTags().contains("dke.atom"))) {
            dpb.vfx.Fx.send((ServerLevel) e.getLevel(), dpb.vfx.Fx.ATOM, pr, pr.position(), net.minecraft.world.phys.Vec3.ZERO, 0xB04CFF,
                    pr instanceof net.minecraft.world.entity.projectile.DragonFireball ? 2.2f : 1.5f, 400);
            return;
        }
        // item_display de las funciones (reliquias, perlas, rocas, proyectiles...): se mueven con tp cada tick; sin interpolacion
        // el cliente los ve a saltos y desfasados. 1 tick de interpolacion los deja suaves y en su sitio.
        if (e.getEntity() instanceof net.minecraft.world.entity.Display.ItemDisplay disp && e.getLevel().dimension() == Level.END
                && disp.getTags().stream().anyMatch(t -> t.startsWith("dke") || t.startsWith("tl_") || t.startsWith("bl_"))
                && ((dpb.mixin.DisplayAccess) disp).dpb$getTeleportDuration() == 0) {
            ((dpb.mixin.DisplayAccess) disp).dpb$setTeleportDuration(1);
            return;
        }
        if (!(e.getEntity() instanceof net.minecraft.world.entity.Mob m) || !isEffectMob(m)) return;
        m.setInvisible(true);
        m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, -1, 0, false, false, false));
    }

    public static boolean isEffectMob(net.minecraft.world.entity.Entity m) {
        boolean creeper = m instanceof net.minecraft.world.entity.monster.Creeper c ? (c.isNoAi() || c.isIgnited())
                : m instanceof net.minecraft.world.entity.Mob mob && mob.isNoAi()
                  && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString().equals("mutantmonsters:mutant_creeper");
        return creeper && m.level().dimension() == net.minecraft.world.level.Level.END;
    }

    private static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof EnderDragon d && FinalRoar.active(d)) FinalRoar.end(d);
        dpb.island.BossOrb.onDeath(e.getEntity());   // DPB mod 1.0.34: almas al orbe del jefe
    }

    private static void onLeave(EntityLeaveLevelEvent e) {
        if (!e.getLevel().isClientSide() && e.getEntity() instanceof EnderDragon d && FinalRoar.active(d)) FinalRoar.end(d);
        // DPB mod 1.0.35: cristal del End roto -> llamaradas en su torre / ejecutor: servidor / forzar: romper un cristal en la pelea
        if (!e.getLevel().isClientSide()) dpb.island.TowerFx.onLeave(e.getEntity());
    }

    /**
     * Durante la pelea con el dragon no aparecen solos endermans mutantes ni zombies (de cualquier tipo): esos solo los
     * trae la raid de Set of Fools (por comando, no pasa por aqui).
     */
    /** Ningun jugador puede volverse invisible en el End (pociones de mobs, cristales, comandos): se ve siempre en la pelea. */
    private static void onEffect(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable e) {
        if (e.getEntity() instanceof net.minecraft.world.entity.player.Player p && p.level().dimension() == Level.END
                && e.getEffectInstance().getEffect().is(net.minecraft.world.effect.MobEffects.INVISIBILITY))
            e.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    private static void onNaturalSpawn(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.dimension() != Level.END || l.getDragons().isEmpty()) return;
        String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType()).toString();
        if (id.equals("mutantmonsters:mutant_enderman") || id.contains("zombie"))
            e.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    // ============================================================================================ isla y estado

    private static boolean pregenDone;

    /**
     * 1.0.2g: la isla se genera nada mas arrancar el mundo (3 s despues), aunque nadie haya entrado al End: asi al llegar
     * ya esta hecha y no se calcula delante del jugador. Solo si no se hizo nunca ($init dke.isl distinto de 4).
     * DPB mod 1.0.34: la construccion es entera en ese tick (Garden.finishNow): al entrar al End ya no se rehace nada /
     * ejecutor: servidor (tick 60) / forzar: mundo nuevo, o /scoreboard players set $init dke.isl 0 y reiniciar el mundo
     */
    private static void pregen(MinecraftServer server) {
        if (server.getTickCount() < 60) { pregenDone = false; return; }   // cada mundo nuevo vuelve a mirar
        if (pregenDone) return;
        pregenDone = true;
        if (dpb.core.Scores.get(server, "$init", "dke.isl", 0) == 4) return;
        var src = server.createCommandSourceStack().withSuppressedOutput().withPermission(4);
        server.getCommands().performPrefixedCommand(src, "function dke:isl/init");
        Dpb.LOG.info("[DPB] isla del End pregenerada al arrancar");
    }

    // DPB mod 1.0.25: tick del servidor de DPB; lo de la pelea solo corre con jugadores en el End / ejecutor: servidor / forzar: entrar al End
    private static void onServerTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        ServerLevel end = server.getLevel(Level.END);
        dpb.qte.Qte.tick(server);   // DPB mod 1.0.31: QTE propio (en cualquier dimension)
        dpb.qte.EnderBladeQte.tick(server);   // DPB mod 1.0.70: QTE de ENDER BLADE en Java
        dpb.command.SkipTo.tick(server);   // DPB mod 1.0.53: /dpb goto
        dpb.command.IntroTrace.tick(server);   // DPB mod 1.0.54: traza de la invocacion en el log
        if (end == null) return;
        pregen(server);
        Garden.tick(end);
        FireTrail.tick(end);
        dpb.island.TowerBloom.tick(end);
        dpb.vfx.SpinTracker.tick();
        dpb.island.TempBlocks.tick(end);   // 1.0.6: magma/lava temporal de ruedas y discos
        // DPB mod 1.0.25: sin jugadores en el End no hay pelea ni nadie que vea los efectos: se salta el resto
        if (end.players().isEmpty()) { GARDEN_MUSIC.clear(); return; }
        dpb.island.CrackFlares.tick(end);   // 1.0.15: llamaradas de las grietas
        dpb.island.CrackFloor.tick(end);    // 1.0.22: suelo invisible de las grietas para los mobs de la raid
        dpb.ai.dragon.ChaosRays.tick(end);
        dpb.ai.dragon.UglyBlades.tick(end);   // DPB mod 1.0.32: espadas curvas de UGLY IMPACT
        dpb.ai.dragon.Bouncing.tick(end);   // DPB mod 1.0.36: BILINEAR/TRILINEAR BOUNCING
        dpb.ai.dragon.PrisonAttacks.tick(end);   // DPB mod 1.0.40: ataques 26-32 de la Chaos Prison (antes variantes del DKE)
        dpb.vfx.DragonAura.tick(end);
        dpb.vfx.DeathBroadcast.tick(end);   // 1.0.2h
        dpb.vfx.CineSkip.tick(end);   // DPB mod 1.0.28: salto de cinematicas (dos clics)
        dpb.ai.dragon.FinalRoar.pushTick(end);   // 1.0.2i
        dpb.ai.dragon.PlaneWave.tick(end);   // 1.0.16: ondas de VIRTUE
        dpb.ai.dragon.DiveWave.tick(end);   // 1.0.4: dano de la onda de los dives
        dpb.island.RaidChest.tick(end);   // 1.0.13: cofre de ender de la raid
        dpb.island.Relics.tick(end);      // DPB mod 1.0.42: fragmento y estrella de la raid (suben y aura)
        dpb.island.TowerFx.tick(end);     // DPB mod 1.0.35: flechas y regeneracion de las torres
        dpb.ai.dragon.DragonTick.tick(end);   // DPB mod 1.0.39: inicio y tick del dragon (antes dragons/ender_dragon_start y dragon_tick)
        dpb.island.EndCrystals.tick(end);     // DPB mod 1.0.39: cristales y su regeneracion (antes crystals/end_crystal_*)
        if (server.getTickCount() % 20 == 0) ArenaGuard.tick(end);
        if (server.getTickCount() % 20 == 0) dpb.island.ProjectileSweep.tick(end);   // 1.0.2h
        if (server.getTickCount() % 10 == 0) gardenMusic(server, end);
    }

    /** Jugadores del End que estan oyendo ascent (las funciones ponen $amb dke.compat = 1 en el jardin tranquilo). */
    private static final java.util.Set<java.util.UUID> GARDEN_MUSIC = new java.util.HashSet<>();

    private static void gardenMusic(MinecraftServer server, ServerLevel end) {
        boolean on = dpb.core.Scores.get(server, "$amb", "dke.compat", 0) == 1;
        GARDEN_MUSIC.removeIf(id -> !(end.getPlayerByUUID(id) instanceof ServerPlayer));
        for (ServerPlayer p : end.players()) {
            if (GARDEN_MUSIC.contains(p.getUUID()) == on) continue;
            if (on) GARDEN_MUSIC.add(p.getUUID()); else GARDEN_MUSIC.remove(p.getUUID());
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,
                    new VfxPayload(VfxPayload.GARDEN_MUSIC, 0, 0, 0, 0, 0, 0, 0, 0, on ? 1f : 0f, 0, 0, 0));
        }
    }
}
