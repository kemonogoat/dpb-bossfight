package dpb.qte;

import dpb.core.Dpb;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * DPB mod 1.0.31: QTE propio del mod (sustituye a qte_engine). El servidor lleva una sesion por jugador y decide el resultado;
 * el cliente solo manda teclas (QteKeyPayload) y dibuja el estado (QtePayload -> vfx.client.QteHud).
 * <pre>
 * Tipos:  press    pulsar una de las teclas antes de que se acabe el tiempo
 *         mash     pulsar target veces (con 2+ teclas, alternandolas en orden)
 *         hold     mantener target ticks (al soltar el progreso baja 1 por tick)
 *         sequence pulsar las teclas en orden; otra tecla de la lista = fallo
 *         choice   se elige al azar una de las teclas; esa = exito, otra de la lista = fallo
 * Teclas: w a s d space shift mouse.left mouse.right (segun los controles del jugador)
 * Opciones: freeze (no se mueve ni salta), protect (sin dano, salvo /kill), hard (tiempo x0,85 en dificil),
 *           strict (press/mash: tecla de otro QTE de la lista = fallo)
 * Marcadores: dke.qte = progreso 0-100 mientras dura (-1 sin QTE); dke.qtr = ultimo resultado (1 exito, 2 fallo)
 * </pre>
 * Las funciones de exito/fallo se ejecutan como el jugador, en su posicion y su dimension (dke:none = nada).
 * DPB mod 1.0.70: desde Java se usa QteSpec (acciones de Java, titulo, texto, color, cadenas, cancelacion); /dpbqte es una
 * envoltura de QteSpec con funciones del jar.
 * Ejecutor: servidor (DragonPrimeBattle.onServerTick, /dpbqte). Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none
 */
public final class Qte {
    private Qte() {}

    public static final String[] KEYS = {"w", "a", "s", "d", "space", "shift", "mouse.left", "mouse.right"};
    public static final String[] TYPES = {"press", "mash", "hold", "sequence", "choice"};
    public static final int PRESS = 0, MASH = 1, HOLD = 2, SEQUENCE = 3, CHOICE = 4;
    public static final int F_FREEZE = 1, F_PROTECT = 2, F_STRICT = 4;
    private static final ResourceLocation FREEZE_ID = ResourceLocation.fromNamespaceAndPath(Dpb.MODID, "qte_freeze");

    private static final class Session {
        int type, step, prog, target, left, total, flags, down;
        int[] keys;
        QteSpec spec, head;
    }

    private static final Map<UUID, Session> ACTIVE = new HashMap<>();

    // DPB mod 1.0.31: indice de una tecla por su nombre (con alias) o -1 / ejecutor: /dpbqte / forzar: -
    public static int key(String s) {
        return switch (s.trim().toLowerCase()) {
            case "w", "up", "forward" -> 0;
            case "a", "left" -> 1;
            case "s", "down", "back" -> 2;
            case "d", "right" -> 3;
            case "space", "jump" -> 4;
            case "shift", "left_shift", "sneak" -> 5;
            case "mouse.left", "lmb", "m1", "left_click", "attack" -> 6;
            case "mouse.right", "rmb", "m2", "right_click", "use" -> 7;
            default -> -1;
        };
    }

    // DPB mod 1.0.31: empieza el QTE de un jugador con funciones del jar / ejecutor: /dpbqte play / forzar: /dpbqte play @s press mouse.left 10 0 dke:none dke:none
    public static void start(ServerPlayer p, int type, int[] keys, int ticks, int target, ResourceLocation ok, ResourceLocation fail, int flags, boolean hard) {
        QteSpec spec = QteSpec.raw(type, keys, ticks, target).fn(ok, fail);
        spec.flags = flags; spec.hard = hard;
        start(p, spec);
    }

    // DPB mod 1.0.70: empieza (o reemplaza sin resultado) el QTE de un jugador desde una receta / ejecutor: QteSpec.play / forzar: /dpbqte play
    public static void start(ServerPlayer p, QteSpec spec) { start(p, spec, spec); }

    private static void start(ServerPlayer p, QteSpec spec, QteSpec head) {
        Session s = new Session();
        s.spec = spec; s.head = head;
        s.type = spec.type; s.keys = spec.keys; s.flags = spec.flags;
        int ticks = spec.ticks;
        if (spec.hard && p.level().getDifficulty() == Difficulty.HARD) ticks = Math.max(1, ticks * 85 / 100);
        s.left = s.total = ticks;
        s.target = spec.target > 0 ? spec.target : switch (s.type) { case MASH -> 10; case HOLD -> 40; default -> 0; };
        if (s.type == CHOICE) s.step = p.getRandom().nextInt(s.keys.length);
        ACTIVE.put(p.getUUID(), s);
        freeze(p, (s.flags & F_FREEZE) != 0);
        score(p, "dke.qte", 0);
        send(p, s, 1);
    }

    // DPB mod 1.0.70: si el jugador tiene un QTE en curso / ejecutor: codigo Java / forzar: /dpbqte play
    public static boolean active(ServerPlayer p) { return ACTIVE.containsKey(p.getUUID()); }

    // DPB mod 1.0.31: corta el QTE de un jugador; runFail = ejecuta su funcion de fallo / ejecutor: /dpbqte stop / forzar: /dpbqte stop @s
    public static boolean stop(ServerPlayer p, boolean runFail) {
        Session s = ACTIVE.get(p.getUUID());
        if (s == null) return false;
        if (runFail) finish(p, s, false);
        else { ACTIVE.remove(p.getUUID()); freeze(p, false); score(p, "dke.qte", -1); send(p, s, 0); }
        return true;
    }

    // DPB mod 1.0.31: si el jugador esta protegido por su QTE (opcion protect) / ejecutor: DragonPrimeBattle.onDamage / forzar: QTE con protect
    public static boolean protects(Entity e) {
        Session s = ACTIVE.get(e.getUUID());
        return s != null && (s.flags & F_PROTECT) != 0;
    }

    // DPB mod 1.0.31: tecla del cliente: aplica la regla del tipo / ejecutor: servidor (QteKeyPayload) / forzar: pulsar durante un QTE
    public static void input(ServerPlayer p, int down, int pressed) {
        Session s = ACTIVE.get(p.getUUID());
        if (s == null) return;
        s.down = down;
        if (pressed < 0 || pressed >= KEYS.length) return;
        int in = indexOf(s.keys, pressed);
        boolean strict = (s.flags & F_STRICT) != 0;
        switch (s.type) {
            case PRESS -> { if (in >= 0) finish(p, s, true); else if (strict) finish(p, s, false); }
            case MASH -> {
                if (s.keys.length > 1 ? pressed == s.keys[s.step % s.keys.length] : in >= 0) { s.step++; s.prog++; }
                else if (strict && in < 0) { finish(p, s, false); return; }
                if (s.prog >= s.target) finish(p, s, true); else send(p, s, 1);
            }
            case SEQUENCE -> {
                if (pressed == s.keys[s.step]) { s.step++; if (s.step >= s.keys.length) finish(p, s, true); else send(p, s, 1); }
                else if (in >= 0) finish(p, s, false);
            }
            case CHOICE -> { if (pressed == s.keys[s.step]) finish(p, s, true); else if (in >= 0) finish(p, s, false); }
            default -> {}
        }
    }

    // DPB mod 1.0.31: cada tick: tiempo, HOLD, progreso y paquete al cliente; jugador desconectado = se borra / ejecutor: servidor
    // (DragonPrimeBattle.onServerTick) / forzar: /dpbqte play
    public static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) return;
        for (UUID id : new ArrayList<>(ACTIVE.keySet())) {
            Session s = ACTIVE.get(id);
            if (s == null) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null || p.isRemoved() || !p.isAlive()) { ACTIVE.remove(id); if (p != null) freeze(p, false); continue; }
            if ((s.spec.cancel != null && s.spec.cancel.test(p)) || (s.head.cancel != null && s.head.cancel.test(p))) { stop(p, false); continue; }   // 1.0.70: el cancelIf de la cabeza vale para toda la cadena
            if (s.type == HOLD) {
                boolean held = false;
                for (int k : s.keys) if ((s.down & (1 << k)) != 0) held = true;
                s.prog = held ? s.prog + 1 : Math.max(0, s.prog - 1);
                if (s.prog >= s.target) { finish(p, s, true); continue; }
            }
            if (--s.left <= 0) { finish(p, s, false); continue; }
            score(p, "dke.qte", progress(s));
            send(p, s, 1);
            if (s.spec.onTick != null) s.spec.onTick.accept(p, progress(s));
        }
    }

    private static int progress(Session s) {
        return switch (s.type) {
            case MASH, HOLD -> Math.min(100, s.prog * 100 / Math.max(1, s.target));
            case SEQUENCE -> s.step * 100 / Math.max(1, s.keys.length);
            default -> 0;
        };
    }

    // DPB mod 1.0.70: acaba el QTE: con cadena, al acertar pasa al siguiente; el ok de la cabeza solo al acabar el ultimo, el fail
    // en cuanto falla uno (cada eslabon puede tener ademas los suyos) / ejecutor: Qte.input/tick / forzar: QteSpec.then
    private static void finish(ServerPlayer p, Session s, boolean ok) {
        ACTIVE.remove(p.getUUID());
        freeze(p, false);
        if (ok) s.prog = s.target;
        send(p, s, ok ? 2 : 3);
        java.util.function.Consumer<ServerPlayer> own = ok ? s.spec.ok : s.spec.fail;
        if (s.spec != s.head && own != null) own.accept(p);
        if (ok && s.spec.next != null) { start(p, s.spec.next, s.head); return; }
        score(p, "dke.qte", -1);
        score(p, "dke.qtr", ok ? 1 : 2);
        java.util.function.Consumer<ServerPlayer> end = ok ? s.head.ok : s.head.fail;
        if (end != null) end.accept(p);
    }

    private static void send(ServerPlayer p, Session s, int state) {
        PacketDistributor.sendToPlayer(p, new QtePayload(state, s.type, s.keys, s.step, s.prog, s.target, s.left, s.total, s.flags,
                s.spec.title, s.spec.hint, s.spec.color));
    }

    private static void freeze(ServerPlayer p, boolean on) {
        AttributeInstance sp = p.getAttribute(Attributes.MOVEMENT_SPEED), jp = p.getAttribute(Attributes.JUMP_STRENGTH);
        if (sp != null) sp.removeModifier(FREEZE_ID);
        if (jp != null) jp.removeModifier(FREEZE_ID);
        if (!on) return;
        AttributeModifier m = new AttributeModifier(FREEZE_ID, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (sp != null) sp.addTransientModifier(m);
        if (jp != null) jp.addTransientModifier(m);
    }

    private static void score(ServerPlayer p, String objective, int v) {
        Scoreboard board = p.getScoreboard();
        Objective obj = board.getObjective(objective);
        if (obj == null) obj = board.addObjective(objective, ObjectiveCriteria.DUMMY, Component.literal(objective), ObjectiveCriteria.RenderType.INTEGER, false, null);
        board.getOrCreatePlayerScore(p, obj).set(v);
    }

    private static int indexOf(int[] a, int v) {
        for (int i = 0; i < a.length; i++) if (a[i] == v) return i;
        return -1;
    }
}
