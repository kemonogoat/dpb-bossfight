package dpb.qte;

import dpb.core.Scores;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DPB mod 1.0.70: logica del QTE de ENDER BLADE en Java (antes ebl/q_tick, q_click, q_engage, q_wtime, q_wt, q_w_ok, q_w_retry,
 * q_chk, q_s_ok, q_t_ok y las llamadas a /dpbqte de x_sq y x_q). Las funciones siguen haciendo la coreografia (hacha, espadas,
 * golpes, castigo q_pen, limpieza q_done/q_rm) y el enlace jugador-hacha sigue en dke.ebqi y los tags dke.ebq.*.
 * <pre>
 * hacha clavada (dke.ebq, ebl/axe_s -> /dpbhook ebq axe): parpadea (ebl/q_axe), vive 140 ticks sin usar / 600 en uso
 * clic derecho en su interaccion (dke.ebq.int) -> engage: 80 ticks para sacarla; QTE MASH W 12 en 60 ticks (freeze);
 *     fallo = reintento a los 3 ticks; se acaba el tiempo = ebl/q_pen; acierto = ebl/x_start (hacha voladora dke.ebx)
 * tajo sorpresa (ebl/x_sq -> /dpbhook ebq slash): PRESS clic izquierdo 10 ticks -> tag dke.ebq.b (bloquea el tajo)
 * lanzar el hacha (ebl/x_q -> /dpbhook ebq throw, solo con dke.ebq.b): PRESS clic izquierdo 10 ticks -> ebl/x_throw
 * sin hacha (dke.ebqx) con su id -> ebl/q_done; $qte dke.compat 0 = sin QTE (aciertos automaticos donde los habia)
 * </pre>
 * Para cambiar los QTE: las recetas estan en mashSpec / slashSpec / throwSpec (QteSpec).
 * Ejecutor: servidor (DragonPrimeBattle.onServerTick, onInteract y /dpbhook ebq). Forzar: /dpb attack ender
 */
public final class EnderBladeQte {
    private EnderBladeQte() {}

    private static final int WINDOW = 80, RETRY = 3, AXE_IDLE = 140, AXE_USED = 600;

    private static final class Duel {
        int id, window, retry;
    }

    private static final List<Entity> AXES = new ArrayList<>();
    private static final Map<UUID, Duel> DUELS = new HashMap<>();

    // ---- recetas de los QTE (cambiar aqui) ----

    // DPB mod 1.0.70: QTE para sacar el hacha / ejecutor: engage y reintento / forzar: /dpb attack ender + clic derecho al hacha
    private static QteSpec mashSpec(Duel d) {
        return QteSpec.mash(12, 60, "w").freeze()
                .ok(p -> pulled(p, d))
                .fail(p -> retry(p, d))
                .cancelIf(p -> !p.getTags().contains("dke.ebq.p"));
    }

    // DPB mod 1.0.70: QTE del tajo sorpresa / ejecutor: slash / forzar: /dpb attack ender
    private static QteSpec slashSpec() {
        return QteSpec.press(10, "mouse.left").ok(p -> p.addTag("dke.ebq.b"));
    }

    // DPB mod 1.0.70: QTE para lanzar el hacha / ejecutor: throwAxe / forzar: /dpb attack ender
    private static QteSpec throwSpec() {
        return QteSpec.press(10, "mouse.left").ok(EnderBladeQte::thrown);
    }

    // ---- ganchos desde las funciones ----

    // DPB mod 1.0.70: apunta una hacha clavada nueva / ejecutor: ebl/axe_s (/dpbhook ebq axe, como el hacha) / forzar: /dpb attack ender
    public static int axe(Entity e) {
        if (e == null) return 0;
        if (!AXES.contains(e)) AXES.add(e);
        return 1;
    }

    // DPB mod 1.0.70: tajo sorpresa: QTE a los jugadores enlazados con esta hacha voladora / ejecutor: ebl/x_sq (/dpbhook ebq slash,
    // como el hacha dke.ebx) / forzar: /dpb attack ender
    public static int slash(Entity axe) {
        if (axe == null || !qteOn(axe.getServer())) return 0;
        int n = 0;
        for (ServerPlayer p : linked(axe, false)) { slashSpec().play(p); n++; }
        return n;
    }

    // DPB mod 1.0.70: QTE de lanzar a los jugadores enlazados que bloquearon / ejecutor: ebl/x_q (/dpbhook ebq throw, como el hacha
    // dke.ebx) / forzar: /dpb attack ender
    public static int throwAxe(Entity axe) {
        if (axe == null || !qteOn(axe.getServer())) return 0;
        int n = 0;
        for (ServerPlayer p : linked(axe, true)) { throwSpec().play(p); n++; }
        return n;
    }

    // ---- eventos ----

    // DPB mod 1.0.70: clic derecho a la interaccion de un hacha clavada = empieza el duelo / ejecutor: NeoForge (EntityInteract) /
    // forzar: /dpb attack ender + clic derecho al hacha
    public static void onInteract(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof Interaction it) || !it.getTags().contains("dke.ebq.int")) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.isSpectator() || p.getTags().contains("dke.ebq.p")) return;
        int id = Scores.get(it, "dke.ebqi", Integer.MIN_VALUE);
        Entity axe = null;
        for (Entity a : AXES) if (!a.isRemoved() && Scores.get(a, "dke.ebqi", Integer.MIN_VALUE) == id) axe = a;
        if (axe == null) axe = find(p.serverLevel(), "dke.ebq", id);
        if (axe == null || axe.getTags().contains("dke.ebq.on")) return;
        engage(p, axe, id);
    }

    // DPB mod 1.0.70: cada tick: hachas clavadas, ventanas, reintentos y duelos sin hacha / ejecutor: DragonPrimeBattle.onServerTick /
    // forzar: /dpb attack ender
    public static void tick(MinecraftServer server) {
        if (AXES.isEmpty() && DUELS.isEmpty()) return;
        for (UUID u : new ArrayList<>(DUELS.keySet())) {
            Duel d = DUELS.get(u);
            ServerPlayer p = server.getPlayerList().getPlayer(u);
            if (p == null || !p.getTags().contains("dke.ebq.p")) { DUELS.remove(u); continue; }
            if (d.window > 0) {
                d.window--;
                if (d.window == 10) p.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1f, 0.5f);
                if (d.window == 0) { fn(p, p, "dke:ebl/q_pen"); if (!p.getTags().contains("dke.ebq.p")) { DUELS.remove(u); continue; } }
            }
            if (d.retry > 0 && --d.retry == 0) mashSpec(d).play(p);
        }
        for (Entity a : new ArrayList<>(AXES)) {
            if (a.isRemoved() || !a.getTags().contains("dke.ebq")) { AXES.remove(a); continue; }
            int c = Scores.get(a, "dke.ebx", 0) + 1;
            Scores.set(a, "dke.ebx", c);
            if (c % 8 == 0 || c % 8 == 4) fn(a, a, "dke:ebl/q_axe");
            boolean on = a.getTags().contains("dke.ebq.on");
            if (on ? c >= AXE_USED : c >= AXE_IDLE) { fn(a, a, on ? "dke:ebl/q_rm" : "dke:ebl/q_gone"); AXES.remove(a); }
        }
        for (UUID u : new ArrayList<>(DUELS.keySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(u);
            if (p != null && find(p.serverLevel(), "dke.ebqx", DUELS.get(u).id) == null) { fn(p, p, "dke:ebl/q_done"); DUELS.remove(u); }
        }
    }

    // ---- pasos ----

    // DPB mod 1.0.70: empieza el duelo con un hacha (antes ebl/q_engage) / ejecutor: onInteract / forzar: clic derecho al hacha
    private static void engage(ServerPlayer p, Entity axe, int id) {
        Duel d = new Duel();
        d.id = id; d.window = WINDOW;
        DUELS.put(p.getUUID(), d);
        Scores.set(p, "dke.ebqi", id);
        ServerLevel l = p.serverLevel();
        for (Entity e : l.getAllEntities())
            if ((e.getTags().contains("dke.ebq.txt") || e.getTags().contains("dke.ebq.int")) && Scores.get(e, "dke.ebqi", Integer.MIN_VALUE) == id) e.discard();
        axe.addTag("dke.ebq.on");
        p.addTag("dke.ebq.p");
        p.removeTag("dke.ebq.b");
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 4, false, false, true));
        p.playNotifySound(SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1f, 0.6f);
        if (qteOn(p.getServer())) mashSpec(d).play(p); else pulled(p, d);
    }

    // DPB mod 1.0.70: hacha sacada: ebl/x_start como el hacha clavada (antes ebl/q_w_ok) / ejecutor: mashSpec / forzar: acertar el QTE
    private static void pulled(ServerPlayer p, Duel d) {
        if (!p.getTags().contains("dke.ebq.p")) return;
        d.window = 0; d.retry = 0;
        Entity axe = find(p.serverLevel(), "dke.ebq", d.id);
        if (axe != null) fn(axe, axe, "dke:ebl/x_start");
    }

    // DPB mod 1.0.70: QTE fallado: otro a los 3 ticks (antes ebl/q_w_retry) / ejecutor: mashSpec / forzar: fallar el QTE
    private static void retry(ServerPlayer p, Duel d) {
        if (!p.getTags().contains("dke.ebq.p")) return;
        d.retry = RETRY;
        p.playNotifySound(SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.4f, 0.5f);
    }

    // DPB mod 1.0.70: lanza las hachas voladoras de este jugador (antes ebl/q_t_ok) / ejecutor: throwSpec / forzar: acertar el QTE
    private static void thrown(ServerPlayer p) {
        if (!p.getTags().contains("dke.ebq.p") || !p.getTags().contains("dke.ebq.b")) return;
        int id = Scores.get(p, "dke.ebqi", Integer.MIN_VALUE);
        p.addTag("dke.ebl.ow");
        for (Entity e : p.serverLevel().getAllEntities()) {
            var t = e.getTags();
            if (e instanceof Display.ItemDisplay && t.contains("dke.ebx") && !t.contains("dke.ebx.th") && !t.contains("dke.ebx.nt")
                    && Scores.get(e, "dke.ebqi", Integer.MIN_VALUE) == id) fn(e, p, "dke:ebl/x_throw");
        }
        p.removeTag("dke.ebl.ow");
    }

    // ---- utilidades ----

    private static boolean qteOn(MinecraftServer s) { return s != null && Scores.get(s, "$qte", "dke.compat", 1) == 1; }

    private static List<ServerPlayer> linked(Entity axe, boolean blocked) {
        int id = Scores.get(axe, "dke.ebqi", Integer.MIN_VALUE);
        List<ServerPlayer> out = new ArrayList<>();
        if (axe.getServer() == null) return out;
        for (ServerPlayer p : axe.getServer().getPlayerList().getPlayers())
            if (p.getTags().contains("dke.ebq.p") && (!blocked || p.getTags().contains("dke.ebq.b"))
                    && Scores.get(p, "dke.ebqi", Integer.MIN_VALUE) == id) out.add(p);
        return out;
    }

    private static Entity find(ServerLevel l, String tag, int id) {
        for (Entity e : l.getAllEntities())
            if (e instanceof Display.ItemDisplay && e.getTags().contains(tag) && Scores.get(e, "dke.ebqi", Integer.MIN_VALUE) == id) return e;
        return null;
    }

    // ejecuta una funcion como 'as' en la posicion de 'at'
    private static void fn(Entity as, Entity at, String f) {
        MinecraftServer s = as.getServer();
        if (s == null || !(at.level() instanceof ServerLevel l)) return;
        CommandSourceStack src = s.createCommandSourceStack().withEntity(as).withLevel(l).withPosition(at.position())
                .withRotation(as.getRotationVector()).withPermission(4).withSuppressedOutput();
        s.getCommands().performPrefixedCommand(src, "function " + f);
    }
}
