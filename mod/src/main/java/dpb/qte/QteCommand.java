package dpb.qte;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

/**
 * DPB mod 1.0.31: /dpbqte (QTE propio, ver Qte para tipos, teclas y opciones).
 * <pre>
 * /dpbqte play &lt;jugadores&gt; &lt;tipo&gt; &lt;teclas&gt; &lt;ticks&gt; &lt;objetivo&gt; &lt;funcion_exito&gt; &lt;funcion_fallo&gt; [opciones]
 *     teclas: una ("w", mouse.left) o varias entre comillas o con + ("w,a,s,d" / w+a+s+d)
 *     objetivo: pulsaciones (mash) o ticks (hold); 0 = por defecto (10 / 40); en los demas tipos no se usa
 *     funciones: id de funcion o dke:none; opciones: freeze protect hard strict (separadas por espacios o comas)
 * /dpbqte stop &lt;jugadores&gt; [fail]     corta el QTE (con fail ejecuta la funcion de fallo)
 * /dpbqte demo &lt;jugadores&gt;             DPB mod 1.0.70: cadena de ejemplo hecha con QteSpec (secuencia, mash, hold)
 * </pre>
 * Ejecutor: funciones del mod. Forzar: /dpbqte play @s sequence w+a+s+d 80 0 dke:none dke:none freeze
 */
public final class QteCommand {
    private QteCommand() {}

    private static final SimpleCommandExceptionType BAD_TYPE = new SimpleCommandExceptionType(Component.literal("Tipo de QTE desconocido (press, mash, hold, sequence, choice)"));
    private static final SimpleCommandExceptionType BAD_KEY = new SimpleCommandExceptionType(Component.literal("Tecla desconocida (w a s d space shift mouse.left mouse.right)"));

    // DPB mod 1.0.31: registra /dpbqte / ejecutor: DragonPrimeBattle.onCommands / forzar: /dpbqte
    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("dpbqte").requires(s -> s.hasPermission(2))
            .then(Commands.literal("play").then(Commands.argument("targets", EntityArgument.players())
                .then(Commands.argument("type", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Qte.TYPES, b))
                .then(Commands.argument("keys", StringArgumentType.string()).suggests((c, b) -> SharedSuggestionProvider.suggest(Qte.KEYS, b))
                .then(Commands.argument("ticks", IntegerArgumentType.integer(1, 6000))
                .then(Commands.argument("target", IntegerArgumentType.integer(0, 6000))
                .then(Commands.argument("ok", ResourceLocationArgument.id())
                .then(Commands.argument("fail", ResourceLocationArgument.id())
                    .executes(c -> play(c, ""))
                    .then(Commands.argument("opts", StringArgumentType.greedyString())
                        .executes(c -> play(c, StringArgumentType.getString(c, "opts"))))))))))))
            .then(Commands.literal("demo").then(Commands.argument("targets", EntityArgument.players()).executes(QteCommand::demo)))
            .then(Commands.literal("stop").then(Commands.argument("targets", EntityArgument.players())
                .executes(c -> stop(c, false))
                .then(Commands.literal("fail").executes(c -> stop(c, true))))));
    }

    private static int play(CommandContext<CommandSourceStack> c, String opts) throws CommandSyntaxException {
        int type = Arrays.asList(Qte.TYPES).indexOf(StringArgumentType.getString(c, "type").toLowerCase());
        if (type < 0) throw BAD_TYPE.create();
        String[] parts = StringArgumentType.getString(c, "keys").split("[,+ ]+");
        int[] keys = new int[parts.length];
        for (int i = 0; i < parts.length; i++) { keys[i] = Qte.key(parts[i]); if (keys[i] < 0) throw BAD_KEY.create(); }
        int flags = 0;
        boolean hard = false;
        for (String o : opts.toLowerCase().split("[, ]+")) {
            switch (o) {
                case "freeze" -> flags |= Qte.F_FREEZE;
                case "protect" -> flags |= Qte.F_PROTECT;
                case "strict" -> flags |= Qte.F_STRICT;
                case "hard" -> hard = true;
                default -> {}
            }
        }
        ResourceLocation ok = ResourceLocationArgument.getId(c, "ok"), fail = ResourceLocationArgument.getId(c, "fail");
        int ticks = IntegerArgumentType.getInteger(c, "ticks"), target = IntegerArgumentType.getInteger(c, "target");
        int n = 0;
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) { Qte.start(p, type, keys, ticks, target, ok, fail, flags, hard); n++; }
        return n;
    }

    // DPB mod 1.0.70: ejemplo de QteSpec: secuencia -> mash -> hold con titulos, textos y colores propios; dice el resultado en el
    // chat del jugador / ejecutor: /dpbqte demo / forzar: /dpbqte demo @s
    private static int demo(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        int n = 0;
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) {
            QteSpec.sequence(60, "w", "a", "s", "d").title("¡ESQUIVA!").hint("W A S D en orden").color(0x5CC8FF)
                    .then(QteSpec.mash(10, 50, "a", "d").title("¡FORCEJEA!").hint("Alterna A y D").color(0xFF8A3C))
                    .then(QteSpec.hold(30, 70, "space").title("¡AGUANTA!").hint("Manten SPACE").color(0xB04CFF).protect())
                    .ok(q -> q.sendSystemMessage(Component.literal("QTE demo: superado")))
                    .fail(q -> q.sendSystemMessage(Component.literal("QTE demo: fallado")))
                    .play(p);
            n++;
        }
        return n;
    }

    private static int stop(CommandContext<CommandSourceStack> c, boolean fail) throws CommandSyntaxException {
        int n = 0;
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) if (Qte.stop(p, fail)) n++;
        return n;
    }
}
