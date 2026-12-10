package net.bandit.hyrule_terrors.ocarina;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.architectury.networking.NetworkManager;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive translucent Ocarina of Time Musical Staff HUD.
 * <ul>
 * <li>Leaves the live world visible behind the staff (no full-screen blur or pause).</li>
 * <li>Play the 5 canonical pitches live with <b>Space + Arrow Keys</b>, <b>Space + WASD</b>, <b>1–5</b>, or direct
 * clicks — nearby players hear you jam in real time!</li>
 * <li>Live 2×2 Songbook above the staff highlights matching note prefixes in gold as you play and displays synced
 * server cooldown timers.</li>
 * </ul>
 */
public final class OcarinaScreen extends Screen {

    private static final int MAX_STAFF_NOTES = 8;

    private final OcarinaOpenScreenPacket initialSync;

    private final long openedAtMs;

    private final List<PlayedNote> played = new ArrayList<>();

    private final int[] buttonFlashTicks = new int[5];

    @Nullable
    private OcarinaSong matchedSong;

    private int matchCelebrationTicks = 0;

    private int openTicks = 0;

    // Cached button bounds for mouse clicks
    private final int[] btnX = new int[5];

    private final int[] btnY = new int[5];

    private int btnW = 46;

    private int btnH = 26;

    private int clearBtnX, clearBtnY, clearBtnW = 54, clearBtnH = 16;

    private int closeBtnX, closeBtnY, closeBtnW = 54, closeBtnH = 16;

    public OcarinaScreen(OcarinaOpenScreenPacket sync) {
        super(Component.translatable("item.hyrule_terrors.ocarina_of_time"));
        this.initialSync = sync;
        this.openedAtMs = System.currentTimeMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Keep the live Hyrule sky and world fully clear behind the translucent staff!
    }

    @Override
    public void tick() {
        super.tick();
        this.openTicks++;
        for (int i = 0; i < buttonFlashTicks.length; i++) {
            if (buttonFlashTicks[i] > 0) {
                buttonFlashTicks[i]--;
            }
        }
        if (this.matchedSong != null) {
            this.matchCelebrationTicks++;
            if (this.matchCelebrationTicks >= 24) {
                this.onClose();
            }
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        if (this.matchedSong != null) {
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_R) {
            this.played.clear();
            return true;
        }
        OcarinaNote note = mapKeyToNote(keyCode);
        if (note != null) {
            playNote(note);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Nullable
    private static OcarinaNote mapKeyToNote(int keyCode) {
        return switch (keyCode) {
            case GLFW.GLFW_KEY_SPACE, GLFW.GLFW_KEY_1 -> OcarinaNote.D4;
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_2 -> OcarinaNote.F4;
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_3 -> OcarinaNote.A4;
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_4 -> OcarinaNote.B4;
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_5 -> OcarinaNote.D5;
            default -> null;
        };
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (inside(mouseX, mouseY, closeBtnX, closeBtnY, closeBtnW, closeBtnH)) {
            this.onClose();
            return true;
        }
        if (this.matchedSong != null) {
            return true;
        }
        if (inside(mouseX, mouseY, clearBtnX, clearBtnY, clearBtnW, clearBtnH)) {
            this.played.clear();
            return true;
        }
        for (int i = 0; i < 5; i++) {
            if (inside(mouseX, mouseY, btnX[i], btnY[i], btnW, btnH)) {
                playNote(OcarinaNote.byId(i));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void playNote(OcarinaNote note) {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(note.sound(), 1.0F, 0.88F));
        NetworkManager.sendToServer(new OcarinaNotePacket(note.id));

        this.buttonFlashTicks[note.id] = 7;
        this.played.add(new PlayedNote(note, this.openTicks));
        while (this.played.size() > MAX_STAFF_NOTES) {
            this.played.removeFirst();
        }

        List<OcarinaNote> seq = this.played.stream().map(p -> p.note).toList();
        OcarinaSong hit = OcarinaSong.matchSuffix(seq);
        if (hit != null) {
            this.matchedSong = hit;
            this.matchCelebrationTicks = 0;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundRegistry.OCARINA_CONFIRM.get(), 1.0F, 0.72F));
            NetworkManager.sendToServer(new OcarinaPlaySongPacket(hit.id));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        int cx = this.width / 2;
        int elapsedSec = (int) ((System.currentTimeMillis() - this.openedAtMs) / 1000L);
        List<OcarinaNote> currentNotes = this.played.stream().map(p -> p.note).toList();

        // ------------------------------------------------------------------ 1. Compact 2x2 Songbook above staff
        int bookW = Math.min(this.width - 24, 344);
        int cardW = (bookW - 8) / 2;
        int cardH = 38;
        int staffW = Math.min(this.width - 24, 344);
        int staffH = 62;
        int totalH = (cardH * 2 + 6) + 12 + staffH + 10 + btnH + 20;
        int topY = Math.max(14, this.height - totalH - 18);

        // Header label above songbook
        Component header = Component.translatable("ocarina.hyrule_terrors.title");
        g.drawCenteredString(this.font, header, cx, topY - 12, 0xFFF5E6B8);

        OcarinaSong[] songs = OcarinaSong.values();
        int bookX0 = cx - bookW / 2;
        for (int i = 0; i < songs.length; i++) {
            OcarinaSong song = songs[i];
            int col = i % 2;
            int row = i / 2;
            int sx = bookX0 + col * (cardW + 8);
            int sy = topY + row * (cardH + 6);
            int remSec = Math.max(0, this.initialSync.remainingSeconds(song) - elapsedSec);
            int prefix = this.matchedSong == song ? song.notes.length : song.matchingPrefixLength(currentNotes);
            renderSongCard(g, song, sx, sy, cardW, cardH, remSec, prefix);
        }

        // ------------------------------------------------------------------ 2. Classic OoT 5-Line Musical Staff
        int staffX0 = cx - staffW / 2;
        int staffY0 = topY + cardH * 2 + 18;
        int staffX1 = staffX0 + staffW;
        int staffY1 = staffY0 + staffH;

        boolean celebrating = this.matchedSong != null;
        int borderAccent = celebrating ? 0xFFFFD84D : 0xFF4BA8FF;
        drawBeveledPanel(g, staffX0, staffY0, staffW, staffH, 0xCC0D1422, borderAccent, 0xCC2C3A52);

        // 5 horizontal musical staff lines
        int lineStartX = staffX0 + 36;
        int lineEndX = staffX1 - 16;
        int firstLineY = staffY0 + 15;
        int lineGap = 8;
        int lineColor = celebrating ? 0xAAFFE484 : 0x88C8D8F0;
        for (int l = 0; l < 5; l++) {
            int ly = firstLineY + l * lineGap;
            g.fill(lineStartX, ly, lineEndX, ly + 1, lineColor);
        }

        // Pixel Treble Clef emblem on left side of staff
        drawPixelClef(g, staffX0 + 12, staffY0 + 13, celebrating ? 0xFFFFE066 : 0xFF8CD6FF);

        // Played notes placed at authentic staff pitch height
        int slotCount = MAX_STAFF_NOTES;
        int usableW = (lineEndX - lineStartX) - 18;
        int stepX = usableW / Math.max(1, slotCount - 1);
        for (int i = 0; i < this.played.size(); i++) {
            PlayedNote pn = this.played.get(i);
            int nx = lineStartX + 10 + i * stepX;
            int ny = firstLineY + pn.note.staffRow * lineGap;
            float age = (this.openTicks - pn.tick) + partialTick;
            float bounce = age < 5.0F ? (float) Math.sin((age / 5.0F) * Math.PI) * 3.0F : 0.0F;
            boolean inMatchedTail = celebrating && i >= this.played.size() - 6;
            drawNoteBadge(g, pn.note, nx, (int) (ny - bounce), inMatchedTail);
        }

        // Match celebration banner floating cleanly over the staff!
        if (this.matchedSong != null) {
            float pulse = 0.85F + 0.15F * Mth.sin((this.matchCelebrationTicks + partialTick) * 0.55F);
            Component banner = Component.translatable(
                "ocarina.hyrule_terrors.played_banner",
                Component.translatable(this.matchedSong.nameKey())
            );
            int bw = this.font.width(banner) + 22;
            int bx = cx - bw / 2;
            int by = staffY0 - 15;
            drawBeveledPanel(g, bx, by, bw, 15, 0xEE18140C, 0xFFFFDA52, 0xCC997622);
            int textCol = (((int) (pulse * 255) & 0xFF) << 24) | 0xFFE97F;
            g.drawCenteredString(this.font, banner, cx, by + 4, textCol);
        } else if (this.played.isEmpty()) {
            Component prompt = Component.translatable("ocarina.hyrule_terrors.prompt");
            g.drawCenteredString(this.font, prompt, cx + 10, staffY0 + staffH / 2 - 4, 0x88B8C8DF);
        }

        // ------------------------------------------------------------------ 3. Five Interactive Note Keys +
        // Clear/Close
        int keysY = staffY1 + 8;
        int gap = 8;
        int totalKeysW = 5 * btnW + 4 * gap;
        int keysX0 = cx - totalKeysW / 2;

        for (int i = 0; i < 5; i++) {
            OcarinaNote note = OcarinaNote.byId(i);
            int bx = keysX0 + i * (btnW + gap);
            this.btnX[i] = bx;
            this.btnY[i] = keysY;
            boolean hovered = inside(mouseX, mouseY, bx, keysY, btnW, btnH);
            boolean lit = this.buttonFlashTicks[i] > 0;
            int bg = lit ? 0xEE2B446E : (hovered ? 0xDD1C2840 : 0xCC11192B);
            int topBorder = lit ? 0xFFFFFFFF : (0xFF000000 | note.buttonRgb);
            drawBeveledPanel(g, bx, keysY, btnW, btnH, bg, topBorder, 0xCC2C3A52);

            int symCol = lit ? 0xFFFFFFFF : (0xFF000000 | note.buttonRgb);
            g.drawCenteredString(this.font, note.symbol + " " + note.pitchName, bx + btnW / 2, keysY + 4, symCol);
            String shortHint = switch (note) {
                case D4 -> "Space/1";
                case F4 -> "Down/2";
                case A4 -> "Right/3";
                case B4 -> "Left/4";
                case D5 -> "Up/5";
            };
            g.drawCenteredString(this.font, shortHint, bx + btnW / 2, keysY + 15, 0xFF9FB2CC);
        }

        // Utility Clear & Close pills neatly tucked beneath keys
        int utilY = keysY + btnH + 6;
        this.clearBtnX = cx - clearBtnW - 6;
        this.clearBtnY = utilY;
        this.closeBtnX = cx + 6;
        this.closeBtnY = utilY;
        drawSmallButton(
            g,
            clearBtnX,
            clearBtnY,
            clearBtnW,
            clearBtnH,
            Component.translatable("ocarina.hyrule_terrors.clear"),
            inside(mouseX, mouseY, clearBtnX, clearBtnY, clearBtnW, clearBtnH)
        );
        drawSmallButton(
            g,
            closeBtnX,
            closeBtnY,
            closeBtnW,
            closeBtnH,
            Component.translatable("ocarina.hyrule_terrors.close"),
            inside(mouseX, mouseY, closeBtnX, closeBtnY, closeBtnW, closeBtnH)
        );

        RenderSystem.disableBlend();
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderSongCard(
        GuiGraphics g,
        OcarinaSong song,
        int x,
        int y,
        int w,
        int h,
        int remSec,
        int matchedPrefix
    ) {
        boolean fullMatch = this.matchedSong == song;
        int accent = fullMatch ? 0xFFFFDF59 : (0xFF000000 | song.accentRgb);
        int bg = fullMatch ? 0xDD272112 : (matchedPrefix >= 2 ? 0xD4142238 : 0xC40E1524);
        drawBeveledPanel(g, x, y, w, h, bg, accent, 0xCC28354C);

        // Song title left, Ready/Cooldown badge right
        g.drawString(
            this.font,
            Component.translatable(song.nameKey()),
            x + 6,
            y + 4,
            0xFF000000 | song.accentRgb,
            true
        );
        String statusStr = remSec <= 0 ? "Ready" : OcarinaManager.formatSeconds(remSec);
        int statusCol = remSec <= 0 ? 0xFF62F291 : 0xFFFFAE52;
        int sw = this.font.width(statusStr);
        g.drawString(this.font, statusStr, x + w - sw - 6, y + 4, statusCol, false);

        // 6-note notation row with live prefix progress highlight!
        int nx = x + 6;
        int ny = y + 15;
        for (int idx = 0; idx < song.notes.length; idx++) {
            OcarinaNote n = song.notes[idx];
            boolean hit = idx < matchedPrefix;
            int col = hit ? 0xFFFFFFFF : (0xFF000000 | n.buttonRgb);
            g.drawString(this.font, n.symbol, nx, ny, col, true);
            if (hit) {
                g.fill(nx - 1, ny + 9, nx + 7, ny + 10, 0xFFFFDF59);
            }
            nx += 13;
        }

        // Concise effect description along bottom line
        Component desc = Component.translatable(song.descKey());
        g.drawString(this.font, desc, x + 6, y + 27, 0xFFAAB8CC, false);
    }

    private void drawNoteBadge(GuiGraphics g, OcarinaNote note, int cx, int cy, boolean goldGlow) {
        int bg = goldGlow ? 0xFFFFE566 : (0xFF000000 | note.buttonRgb);
        int rim = goldGlow ? 0xFFFFFFFF : (0xFF000000 | note.highlightRgb);
        // 11x11 rounded pixel circle badge
        g.fill(cx - 4, cy - 5, cx + 5, cy + 6, rim);
        g.fill(cx - 5, cy - 4, cx + 6, cy + 5, rim);
        g.fill(cx - 4, cy - 4, cx + 5, cy + 5, bg);
        int textCol = note == OcarinaNote.D4 && !goldGlow ? 0xFFFFFFFF : 0xFF1A140A;
        int tw = this.font.width(note.symbol);
        g.drawString(this.font, note.symbol, cx - tw / 2 + 1, cy - 3, textCol, false);
    }

    private static void drawPixelClef(GuiGraphics g, int x, int y, int col) {
        // Stylized compact treble clef glyph (14x34 px)
        g.fill(x + 6, y + 1, x + 8, y + 32, col); // Vertical stem
        g.fill(x + 7, y, x + 10, y + 3, col); // Top curl
        g.fill(x + 9, y + 3, x + 11, y + 9, col); // Upper loop right
        g.fill(x + 6, y + 9, x + 10, y + 12, col); // Waist crossing
        g.fill(x + 2, y + 12, x + 6, y + 16, col); // Lower belly left
        g.fill(x + 1, y + 16, x + 4, y + 23, col); // Belly outer left
        g.fill(x + 3, y + 23, x + 11, y + 26, col); // Belly bottom
        g.fill(x + 9, y + 17, x + 12, y + 24, col); // Belly outer right
        g.fill(x + 6, y + 16, x + 10, y + 18, col); // Inner spiral hook
        g.fill(x + 3, y + 31, x + 7, y + 34, col); // Bottom flourish dot
    }

    private static void drawBeveledPanel(
        GuiGraphics g,
        int x,
        int y,
        int w,
        int h,
        int fill,
        int topAccent,
        int border
    ) {
        int x1 = x + w;
        int y1 = y + h;
        g.fill(x + 2, y, x1 - 2, y1, fill);
        g.fill(x, y + 2, x + 2, y1 - 2, fill);
        g.fill(x1 - 2, y + 2, x1, y1 - 2, fill);
        g.fill(x + 2, y, x1 - 2, y + 1, topAccent);
        g.fill(x + 2, y1 - 1, x1 - 2, y1, border);
        g.fill(x, y + 2, x + 1, y1 - 2, border);
        g.fill(x1 - 1, y + 2, x1, y1 - 2, border);
    }

    private void drawSmallButton(GuiGraphics g, int x, int y, int w, int h, Component label, boolean hovered) {
        drawBeveledPanel(
            g,
            x,
            y,
            w,
            h,
            hovered ? 0xDD22314A : 0xBB101724,
            hovered ? 0xFF7CD4FF : 0xFF4A607D,
            0xCC28354C
        );
        g.drawCenteredString(this.font, label, x + w / 2, y + 4, hovered ? 0xFFFFFFFF : 0xFFCBD8EB);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private record PlayedNote(
        OcarinaNote note,
        int tick
    ) {}
}
