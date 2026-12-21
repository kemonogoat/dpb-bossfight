package dpb.qte;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * DPB mod 1.0.70: receta de un QTE para codigo Java (sin funciones del jar de por medio). Se crea con una fabrica, se ajusta
 * encadenando y se lanza con {@link #play}. Ejemplos:
 * <pre>
 * QteSpec.mash(12, 60, "w").freeze().title("¡SACA EL HACHA!").ok(p -> ...).fail(p -> ...).play(player);
 * QteSpec.press(10, "mouse.left").hint("Bloquea la espada").color(0xFF4A4A).ok(p -> p.addTag("x")).play(player);
 * QteSpec.sequence(50, "w", "a", "s", "d").then(QteSpec.hold(30, 60, "space")).ok(p -> ...).play(player);   // cadena
 * </pre>
 * Fabricas: press(ticks, teclas) / mash(pulsaciones, ticks, teclas) / hold(ticks_mantener, ticks, teclas) /
 * sequence(ticks, teclas) / choice(ticks, teclas). Teclas: nombres de Qte.KEYS (y sus alias).
 * Ajustes: freeze, protect, strict, hard (tiempo x0,85 en dificil), title (titulo del HUD), hint (texto bajo la barra),
 * color (color del titulo y del borde de las teclas, 0xRRGGBB), ok / fail (al acertar / fallar), onTick (cada tick con el
 * progreso 0-100), cancelIf (si se cumple, se corta sin resultado), then (QTE siguiente al acertar; el ok de la cadena se
 * ejecuta al acabar el ultimo, el fail en cuanto falle cualquiera), fn (funciones del jar como ok / fail).
 * Ejecutor: codigo Java del servidor (y /dpbqte play por debajo). Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none
 */
public final class QteSpec {
    int type, ticks, target, flags;
    int[] keys;
    boolean hard;
    String title = "", hint = "";
    int color = -1;
    Consumer<ServerPlayer> ok, fail;
    BiConsumer<ServerPlayer, Integer> onTick;
    Predicate<ServerPlayer> cancel;
    QteSpec next;

    private QteSpec(int type, int ticks, int target, String... keys) {
        this.type = type; this.ticks = Math.max(1, ticks); this.target = target; this.keys = parse(keys);
    }

    // DPB mod 1.0.70: fabricas de cada tipo / ejecutor: codigo Java / forzar: ver ejemplos de la cabecera
    public static QteSpec press(int ticks, String... keys) { return new QteSpec(Qte.PRESS, ticks, 0, keys); }
    public static QteSpec mash(int presses, int ticks, String... keys) { return new QteSpec(Qte.MASH, ticks, presses, keys); }
    public static QteSpec hold(int holdTicks, int ticks, String... keys) { return new QteSpec(Qte.HOLD, ticks, holdTicks, keys); }
    public static QteSpec sequence(int ticks, String... keys) { return new QteSpec(Qte.SEQUENCE, ticks, 0, keys); }
    public static QteSpec choice(int ticks, String... keys) { return new QteSpec(Qte.CHOICE, ticks, 0, keys); }

    // DPB mod 1.0.70: receta con indices de tecla ya resueltos (la usa /dpbqte) / ejecutor: QteCommand / forzar: /dpbqte play
    static QteSpec raw(int type, int[] keys, int ticks, int target) {
        QteSpec s = new QteSpec(type, ticks, target);
        s.keys = keys;
        return s;
    }

    public QteSpec freeze() { flags |= Qte.F_FREEZE; return this; }
    public QteSpec protect() { flags |= Qte.F_PROTECT; return this; }
    public QteSpec strict() { flags |= Qte.F_STRICT; return this; }
    public QteSpec hard() { hard = true; return this; }
    public QteSpec title(String t) { title = t == null ? "" : t; return this; }
    public QteSpec hint(String h) { hint = h == null ? "" : h; return this; }
    public QteSpec color(int rgb) { color = rgb & 0xFFFFFF; return this; }
    public QteSpec ok(Consumer<ServerPlayer> c) { ok = c; return this; }
    public QteSpec fail(Consumer<ServerPlayer> c) { fail = c; return this; }
    public QteSpec onTick(BiConsumer<ServerPlayer, Integer> c) { onTick = c; return this; }
    public QteSpec cancelIf(Predicate<ServerPlayer> p) { cancel = p; return this; }

    // DPB mod 1.0.70: encadena otro QTE al acertar este (se puede repetir: a.then(b).then(c)) / ejecutor: codigo Java / forzar: -
    public QteSpec then(QteSpec n) {
        QteSpec s = this;
        while (s.next != null) s = s.next;
        s.next = n;
        return this;
    }

    // DPB mod 1.0.70: funciones del jar como resultado (dke:none o null = nada) / ejecutor: codigo Java, /dpbqte / forzar: /dpbqte play
    public QteSpec fn(ResourceLocation okFn, ResourceLocation failFn) {
        ok = run(okFn);
        fail = run(failFn);
        return this;
    }

    // DPB mod 1.0.70: lanza el QTE (reemplaza sin resultado el que tuviera el jugador) / ejecutor: codigo Java / forzar: -
    public void play(ServerPlayer p) { Qte.start(p, this); }

    // DPB mod 1.0.70: accion que ejecuta una funcion del jar como el jugador, en su posicion / ejecutor: QteSpec.fn / forzar: -
    public static Consumer<ServerPlayer> run(ResourceLocation fn) {
        if (fn == null || fn.getPath().equals("none")) return null;
        return p -> {
            MinecraftServer server = p.getServer();
            if (server != null) server.getCommands().performPrefixedCommand(
                    p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "function " + fn);
        };
    }

    private static int[] parse(String... names) {
        int[] k = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            k[i] = Qte.key(names[i]);
            if (k[i] < 0) throw new IllegalArgumentException("Tecla de QTE desconocida: " + names[i]);
        }
        return k;
    }
}
