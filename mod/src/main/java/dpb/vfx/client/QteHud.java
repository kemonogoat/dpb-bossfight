package dpb.vfx.client;

import com.mojang.blaze3d.platform.InputConstants;
import dpb.qte.Qte;
import dpb.qte.QteKeyPayload;
import dpb.qte.QtePayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * DPB mod 1.0.31: QTE en el cliente. Recibe el estado del servidor (QtePayload), lee las teclas del jugador segun sus controles
 * (adelante, izquierda, atras, derecha, saltar, agacharse, atacar, usar) y las manda (QteKeyPayload); los clics del raton que
 * pide el QTE se consumen (no pegan ni usan objetos). Dibuja en el centro-abajo: titulo, teclas (pulsan al tocarlas; en
 * secuencia las hechas en verde y la actual brillando; hold se llena), contador de mash, barra de tiempo y el resultado
 * (verde que crece / rojo que tiembla) con sonidos propios.
 * DPB mod 1.0.70: titulo, texto bajo la barra (hint) y color propios de QteSpec.
 * Ejecutor: cliente. Forzar: /dpbqte play @s mash w 60 12 dke:none dke:none
 */
public final class QteHud {
    private QteHud() {}

    private static final String[] LABEL = {"W", "A", "S", "D", "SPACE", "SHIFT", "", ""};
    private static final String[] TITLE = {"¡PULSA!", "¡MACHACA!", "¡MANTÉN!", "¡SECUENCIA!", "¡REACCIONA!"};
    private static final int RESULT = 14;
    private static QtePayload cur;
    private static int state, seen, resultT, down;
    private static final long[] pressAt = new long[8];
    private static int mouseDown;

    // DPB mod 1.0.31: se apunta al repartidor y a las entradas / ejecutor: DragonPrimeBattle (cliente) / forzar: arrancar el cliente
    public static void init() {
        ClientHub.tick(QteHud::onTick);
        ClientHub.gui(QteHud::onGui);
        NeoForge.EVENT_BUS.addListener(QteHud::onKey);
        NeoForge.EVENT_BUS.addListener(QteHud::onMouse);
    }

    // DPB mod 1.0.31: estado del servidor; al empezar suena y lee las teclas ya pulsadas; al acabar, sonido y animacion / ejecutor:
    // cliente (red) / forzar: /dpbqte play
    public static void handle(QtePayload p) {
        Minecraft mc = Minecraft.getInstance();
        if (p.state() == 1 && state != 1) {
            play(SoundEvents.NOTE_BLOCK_BELL.value(), 1.2f, 0.5f);
            mouseDown = 0; down = -1;
        }
        if (p.state() == 2) { play(SoundEvents.NOTE_BLOCK_PLING.value(), 2f, 0.7f); play(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4f, 1f); }
        if (p.state() == 3) { play(SoundEvents.NOTE_BLOCK_BASS.value(), 0.5f, 0.9f); play(SoundEvents.SHIELD_BREAK, 1.6f, 0.4f); }
        cur = p; state = p.state(); seen = 0;
        resultT = p.state() >= 2 ? RESULT : 0;
        if (mc.player == null) state = 0;
    }

    private static void play(SoundEvent s, float pitch, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol));
    }

    private static KeyMapping map(int i) {
        var o = Minecraft.getInstance().options;
        return switch (i) {
            case 0 -> o.keyUp; case 1 -> o.keyLeft; case 2 -> o.keyDown; case 3 -> o.keyRight;
            case 4 -> o.keyJump; case 5 -> o.keyShift; case 6 -> o.keyAttack; default -> o.keyUse;
        };
    }

    private static boolean wants(int k) {
        if (cur == null) return false;
        for (int x : cur.keys()) if (x == k) return true;
        return false;
    }

    private static boolean active() { return state == 1 && Minecraft.getInstance().screen == null; }

    private static void pressed(int k) {
        pressAt[k] = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        if (wants(k)) play(SoundEvents.NOTE_BLOCK_HAT.value(), 1.6f, 0.35f);
        down = mask();
        PacketDistributor.sendToServer(new QteKeyPayload(down, k));
    }

    private static int mask() {
        int m = mouseDown;
        for (int i = 0; i < 6; i++) if (map(i).isDown()) m |= 1 << i;
        return m;
    }

    // DPB mod 1.0.31: tecla del teclado durante un QTE / ejecutor: cliente (InputEvent.Key) / forzar: pulsar W en /dpbqte play
    private static void onKey(InputEvent.Key e) {
        if (!active() || e.getAction() != GLFW.GLFW_PRESS) return;
        InputConstants.Key key = InputConstants.getKey(e.getKey(), e.getScanCode());
        for (int i = 0; i < 6; i++) if (map(i).isActiveAndMatches(key)) { pressed(i); return; }
    }

    // DPB mod 1.0.31: clic durante un QTE; si el QTE usa ese boton, se consume / ejecutor: cliente (InputEvent.MouseButton.Pre) /
    // forzar: clic en /dpbqte play @s press mouse.left 40 0 dke:none dke:none
    private static void onMouse(InputEvent.MouseButton.Pre e) {
        if (!active()) return;
        InputConstants.Key key = InputConstants.Type.MOUSE.getOrCreate(e.getButton());
        for (int i = 6; i < 8; i++) {
            if (!map(i).isActiveAndMatches(key)) continue;
            if (e.getAction() == GLFW.GLFW_PRESS) { mouseDown |= 1 << i; pressed(i); }
            else if (e.getAction() == GLFW.GLFW_RELEASE) { mouseDown &= ~(1 << i); down = mask(); PacketDistributor.sendToServer(new QteKeyPayload(down, -1)); }
            if (wants(i)) e.setCanceled(true);
            return;
        }
    }

    private static void onTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { state = 0; resultT = 0; return; }
        if (resultT > 0) resultT--;
        if (state != 1) return;
        if (++seen > 10) { state = 0; return; }   // el servidor manda cada tick: sin noticias, ya no hay QTE
        int m = mc.screen == null ? mask() : 0;
        if (m != down) { down = m; PacketDistributor.sendToServer(new QteKeyPayload(m, -1)); }
    }

    // DPB mod 1.0.70: dibujo del QTE (+ titulo/hint/color de QteSpec) / ejecutor: cliente (RenderGuiEvent.Post) / forzar: /dpbqte play
    private static void onGui(RenderGuiEvent.Post e) {
        if (cur == null || (state != 1 && resultT <= 0)) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = e.getGuiGraphics();
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = mc.level == null ? 0 : mc.level.getGameTime();
        float time = now + pt;
        boolean res = state != 1;
        float rk = res ? 1f - (resultT - pt) / RESULT : 0f;   // 0 -> 1 durante la animacion del resultado
        int alpha = res ? (int) (255 * Math.max(0f, 1f - rk * rk)) : 255;
        if (alpha <= 4) return;
        int W = g.guiWidth(), H = g.guiHeight(), cx = W / 2, cy = (int) (H * 0.66f);
        int type = cur.kind();
        int[] keys = type == Qte.CHOICE ? new int[]{cur.keys()[Math.min(cur.step(), cur.keys().length - 1)]} : cur.keys();
        int shake = state == 3 ? (int) (Math.sin(time * 3.1) * 4 * (1f - rk)) : 0;
        float pulse = 0.5f + 0.5f * (float) Math.sin(time * 0.6);

        g.pose().pushPose();
        g.pose().translate(cx + shake, cy, 0);
        if (state == 2) { float s = 1f + 0.35f * rk; g.pose().scale(s, s, 1); }

        // titulo
        boolean own = cur.title() != null && !cur.title().isEmpty();
        String title = state == 2 ? "¡BIEN!" : state == 3 ? "¡FALLO!" : own ? cur.title() : TITLE[Math.min(type, TITLE.length - 1)];
        int tc = state == 2 ? 0x5CFF7A : state == 3 ? 0xFF4A4A : cur.color() >= 0 ? cur.color() : 0xE6D2FF;
        g.pose().pushPose();
        g.pose().scale(1.5f, 1.5f, 1);
        g.drawCenteredString(mc.font, title, 0, -30, (alpha << 24) | tc);
        g.pose().popPose();

        // teclas
        int gap = 4, total = -gap;
        for (int k : keys) total += capW(k) + gap;
        int x = -total / 2;
        for (int i = 0; i < keys.length; i++) {
            int k = keys[i], w = capW(k), h = 22;
            boolean hot = !res && (now - pressAt[k] < 3 || (down & (1 << k)) != 0);
            int dy = hot ? 1 : 0;
            int border, fill = 0xC0140A1E;
            if (state == 2) border = 0x5CFF7A;
            else if (state == 3) border = 0xFF4A4A;
            else if (type == Qte.SEQUENCE && i < cur.step()) { border = 0x5CFF7A; fill = 0xC0164A22; }
            else if (type == Qte.SEQUENCE && i > cur.step()) border = 0x6A5A80;
            else if (type == Qte.MASH && keys.length > 1 && i != cur.step() % keys.length) border = 0x6A5A80;
            else border = lerp(cur.color() >= 0 ? cur.color() : 0xB04CFF, 0xFFD23C, pulse);
            int a = alpha << 24;
            g.fill(x, dy, x + w, h + dy, (Math.min(alpha, fill >>> 24) << 24) | (fill & 0xFFFFFF));
            if (type == Qte.HOLD && cur.target() > 0) {   // relleno de hold desde abajo
                int fh = (int) (h * Math.min(1f, cur.prog() / (float) cur.target()));
                g.fill(x + 1, h + dy - fh, x + w - 1, h + dy, a | 0xB04CFF);
            }
            if (hot) g.fill(x + 1, dy + 1, x + w - 1, h + dy - 1, (Math.min(alpha, 0x50) << 24) | 0xFFFFFF);
            frame(g, x, dy, w, h, a | border);
            if (k >= 6) mouse(g, x + w / 2 - 5, dy + 3, k == 6, a | border, a);
            else g.drawCenteredString(mc.font, LABEL[k], x + w / 2, dy + 7, a | 0xFFFFFF);
            x += w + gap;
        }

        // contador de mash
        if (type == Qte.MASH && !res)
            g.drawCenteredString(mc.font, cur.prog() + " / " + cur.target(), 0, 27, (alpha << 24) | 0xFFD23C);

        // barra de tiempo
        if (!res && cur.total() > 0) {
            float f = Math.max(0f, Math.min(1f, (cur.left() - pt) / cur.total()));
            int bw = Math.max(80, total + 20), by = type == Qte.MASH ? 39 : 28;
            g.fill(-bw / 2 - 1, by - 1, bw / 2 + 1, by + 3, 0xA0000000);
            int col = f > 0.35f ? lerp(0xFF4A4A, 0xE6D2FF, (f - 0.35f) / 0.65f) : 0xFF4A4A;
            if (f < 0.25f && (int) (time * 0.5) % 2 == 0) col = 0xFFFFFF;
            int fw = (int) (bw * f);
            g.fill(-fw / 2, by, fw / 2, by + 2, 0xFF000000 | col);
            if (cur.hint() != null && !cur.hint().isEmpty())
                g.drawCenteredString(mc.font, cur.hint(), 0, by + 8, (alpha << 24) | 0xC8C0D8);
        }
        g.pose().popPose();
    }

    private static int capW(int k) { return k == 4 ? 64 : k == 5 ? 42 : 22; }

    private static void frame(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c); g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c); g.fill(x + w - 1, y, x + w, y + h, c);
    }

    // raton de 10x16 con el boton pedido encendido
    private static void mouse(GuiGraphics g, int x, int y, boolean left, int on, int a) {
        int line = a | 0xFFFFFF;
        g.fill(left ? x : x + 5, y, left ? x + 5 : x + 10, y + 6, on);
        frame(g, x, y, 10, 16, line);
        g.fill(x, y + 6, x + 10, y + 7, line);
        g.fill(x + 5, y, x + 6, y + 6, line);
    }

    private static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int gg = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (r << 16) | (gg << 8) | bl;
    }
}
