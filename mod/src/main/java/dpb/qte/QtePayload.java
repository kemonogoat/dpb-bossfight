package dpb.qte;

import dpb.core.Dpb;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * DPB mod 1.0.31: servidor -> cliente: estado del QTE de este jugador, cada tick mientras dura y una vez al acabar (lo dibuja
 * vfx.client.QteHud). state: 0 nada, 1 en curso, 2 superado, 3 fallado. keys = indices de Qte.KEYS en orden; step = tecla
 * actual (SEQUENCE) o correcta (CHOICE); prog/target = progreso (MASH pulsaciones, HOLD ticks); left/total = ticks.
 * DPB mod 1.0.70: + title / hint ("" = por defecto / nada) y color (-1 = por defecto) de QteSpec.
 * Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none
 */
public record QtePayload(int state, int kind, int[] keys, int step, int prog, int target, int left, int total, int flags,
                         String title, String hint, int color)
        implements CustomPacketPayload {
    public static final Type<QtePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Dpb.VFX_NAMESPACE, "qte"));
    public static final StreamCodec<FriendlyByteBuf, QtePayload> CODEC = StreamCodec.of(QtePayload::write, QtePayload::read);

    private static void write(FriendlyByteBuf b, QtePayload p) {
        b.writeVarInt(p.state); b.writeVarInt(p.kind); b.writeVarIntArray(p.keys); b.writeVarInt(p.step);
        b.writeVarInt(p.prog); b.writeVarInt(p.target); b.writeVarInt(p.left); b.writeVarInt(p.total); b.writeVarInt(p.flags);
        b.writeUtf(p.title, 64); b.writeUtf(p.hint, 128); b.writeInt(p.color);
    }

    private static QtePayload read(FriendlyByteBuf b) {
        return new QtePayload(b.readVarInt(), b.readVarInt(), b.readVarIntArray(), b.readVarInt(), b.readVarInt(), b.readVarInt(),
                b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readUtf(64), b.readUtf(128), b.readInt());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
