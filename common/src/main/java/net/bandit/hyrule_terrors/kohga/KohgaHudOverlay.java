package net.bandit.hyrule_terrors.kohga;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.List;

/**
 * Client-side Breath of the Wild / Tears of the Kingdom HUD presentation for Master Kohga:
 * <ul>
 * <li><b>Boss Intro Title Card:</b> Large warm-ivory stylized title ("MASTER KOHGA"), animated center-expanding ivory
 * divider rule, subtle cinematic shadow band, and crisp italic subtitle ("Leader of the Yiga Clan").</li>
 * <li><b>BotW Dialogue Box:</b> Sleek lower-screen beveled translucent dark panel above the hotbar with a floating
 * speaker nameplate pill, miniature pixel Yiga Eye emblem, typewriter text reveal with soft blips, and animated
 * bouncing continue pip — completely replacing chat spam!</li>
 * </ul>
 */
public final class KohgaHudOverlay {

    // Active Title Card state
    private static Component titleText = Component.empty();

    private static Component subtitleText = Component.empty();

    private static int titleElapsed = 0;

    private static int titleDuration = 0;

    private static int titleAccent = 0xD92B34;

    // Active Dialogue Box state
    private static String dialogueFullText = "";

    private static Component dialogueSpeaker = Component.empty();

    private static int dialogueElapsed = 0;

    private static int dialogueDuration = 0;

    private static int dialogueAccent = 0xD92B34;

    private static boolean dialogueIsNavi = false;

    private static int lastTypedChars = 0;

    private KohgaHudOverlay() {}

    public static void registerNetworking() {
        NetworkManager.registerReceiver(
            NetworkManager.Side.S2C,
            KohgaHudPacket.TYPE,
            KohgaHudPacket.STREAM_CODEC,
            (packet, context) -> context.queue(() -> handlePacket(packet))
        );
    }

    public static void initClient() {
        ClientTickEvent.CLIENT_POST.register(KohgaHudOverlay::onClientTick);
        ClientGuiEvent.RENDER_HUD.register(KohgaHudOverlay::onRenderHud);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> reset());
    }

    public static void reset() {
        titleDuration = 0;
        titleElapsed = 0;
        dialogueDuration = 0;
        dialogueElapsed = 0;
        dialogueFullText = "";
        dialogueIsNavi = false;
        lastTypedChars = 0;
    }

    private static void handlePacket(KohgaHudPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (packet.kind() == KohgaHudPacket.KIND_TITLE_CARD) {
            titleText = Component.translatable(packet.primaryKey()).withStyle(ChatFormatting.BOLD);
            subtitleText = Component.translatable(packet.secondaryKey()).withStyle(ChatFormatting.ITALIC);
            titleElapsed = 0;
            titleDuration = Math.max(45, packet.durationTicks());
            titleAccent = packet.accentRgb();
            if (mc.player != null) {
                if (titleAccent == 0xD92B34) {
                    mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.RAID_HORN.value(), 0.72F, 0.30F));
                }
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_ACTIVATE, 0.82F, 0.28F));
            }
        } else if (packet.kind() == KohgaHudPacket.KIND_DIALOGUE) {
            dialogueFullText = Component.translatable(packet.primaryKey()).getString();
            dialogueSpeaker = Component.translatable(packet.secondaryKey()).withStyle(ChatFormatting.ITALIC);
            dialogueElapsed = 0;
            dialogueDuration = Math.max(55, packet.durationTicks());
            dialogueAccent = packet.accentRgb();
            dialogueIsNavi = false;
            lastTypedChars = 0;
        } else if (packet.kind() == KohgaHudPacket.KIND_NAVI_DIALOGUE) {
            // Never cut off an active boss dialogue line with ambient fairy chatter!
            if (dialogueDuration > 0 && !dialogueIsNavi) {
                return;
            }
            dialogueFullText = Component.translatable(packet.primaryKey()).getString();
            dialogueSpeaker = Component.translatable(packet.secondaryKey()).withStyle(ChatFormatting.ITALIC);
            dialogueElapsed = 0;
            dialogueDuration = Math.max(60, packet.durationTicks());
            dialogueAccent = packet.accentRgb();
            dialogueIsNavi = true;
            lastTypedChars = 0;
        }
    }

    private static void onClientTick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            reset();
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        if (titleDuration > 0) {
            titleElapsed++;
            if (titleElapsed >= titleDuration) {
                titleDuration = 0;
            }
        }
        if (dialogueDuration > 0) {
            dialogueElapsed++;
            // Soft BotW typewriter dialogue blip every few revealed characters
            int revealed = Math.min(dialogueFullText.length(), (int) (dialogueElapsed * 2.2F));
            if (revealed > lastTypedChars && revealed <= dialogueFullText.length()) {
                if (revealed - lastTypedChars >= 2 && (dialogueElapsed % 2 == 0)) {
                    char ch = dialogueFullText.charAt(Math.max(0, revealed - 1));
                    if (ch != ' ' && ch != '.' && ch != ',') {
                        if (dialogueIsNavi) {
                            float pitch = 1.45F + ((revealed * 29) % 8) * 0.035F;
                            mc.getSoundManager()
                                .play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), pitch, 0.06F));
                        } else {
                            float pitch = 1.05F + ((revealed * 37) % 10) * 0.025F;
                            mc.getSoundManager()
                                .play(
                                    SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), pitch, 0.10F)
                                );
                        }
                    }
                }
                lastTypedChars = revealed;
            }
            if (dialogueElapsed >= dialogueDuration) {
                dialogueDuration = 0;
                dialogueFullText = "";
            }
        }
    }

    private static void onRenderHud(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) {
            return;
        }
        float pt = deltaTracker.getGameTimeDeltaPartialTick(true);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (titleDuration > 0) {
            renderTitleCard(g, mc.font, pt);
        }
        if (dialogueDuration > 0 && !dialogueFullText.isEmpty()) {
            renderDialogueBox(g, mc.font, pt);
        }

        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------ 1. BotW / TotK Boss Intro Title Card

    private static void renderTitleCard(GuiGraphics g, Font font, float pt) {
        float t = titleElapsed + pt;
        float fadeIn = Mth.clamp(t / 10.0F, 0.0F, 1.0F);
        float fadeOut = Mth.clamp((titleDuration - t) / 14.0F, 0.0F, 1.0F);
        float alpha = Math.min(fadeIn, fadeOut);
        if (alpha <= 0.02F) {
            return;
        }

        int sw = g.guiWidth();
        int sh = g.guiHeight();
        int cx = sw / 2;
        int cy = (int) (sh * 0.28F);

        // Smooth ease-out expansion for the crisp BotW ivory divider line!
        float lineProgress = 1.0F - (float) Math.pow(1.0F - Mth.clamp(t / 16.0F, 0.0F, 1.0F), 3.0D);
        float titleScale = 2.45F;
        int scaledTitleW = (int) (font.width(titleText) * titleScale);
        int subW = font.width(subtitleText);
        int targetHalfLine = Math.max(Math.max(scaledTitleW, subW) / 2 + 28, 118);
        int halfLine = Math.max(4, (int) (targetHalfLine * lineProgress));

        // Subtle cinematic smoky vignette backdrop band (top & bottom fade cleanly to 0 alpha!)
        int bandHalfW = targetHalfLine + 44;
        int bgMidAlpha = (int) (alpha * 112.0F);
        int bgMidCol = (bgMidAlpha << 24) | 0x0E0B0D;
        g.fillGradient(cx - bandHalfW, cy - 34, cx + bandHalfW, cy - 6, 0x000E0B0D, bgMidCol);
        g.fill(cx - bandHalfW, cy - 6, cx + bandHalfW, cy + 16, bgMidCol);
        g.fillGradient(cx - bandHalfW, cy + 16, cx + bandHalfW, cy + 36, bgMidCol, 0x000E0B0D);

        // Large warm cream-ivory title ("MASTER KOHGA") with soft depth shadow
        int ivoryCol = withAlpha(0xFFF7EED6, alpha);
        int shadowCol = withAlpha(0xFF1A100E, alpha * 0.78F);
        float slideY = (1.0F - lineProgress) * 4.0F;

        g.pose().pushPose();
        g.pose().translate(cx, cy - 23.0F - slideY, 0.0F);
        g.pose().scale(titleScale, titleScale, 1.0F);
        int rawTitleW = font.width(titleText);
        g.drawString(font, titleText, -rawTitleW / 2 + 1, 1, shadowCol, false);
        g.drawString(font, titleText, -rawTitleW / 2, 0, ivoryCol, false);
        g.pose().popPose();

        // Crisp center-expanding BotW ivory horizontal rule + subtle crimson-gold center diamond pip
        int lineY = cy + 2;
        int ruleCol = withAlpha(0xFFF2EDE0, alpha * 0.92F);
        int ruleShadow = withAlpha(0xFF120C0C, alpha * 0.55F);
        g.fill(cx - halfLine, lineY + 1, cx + halfLine, lineY + 2, ruleShadow);
        g.fill(cx - halfLine, lineY, cx + halfLine, lineY + 1, ruleCol);
        if (halfLine > 16) {
            int tipCol = withAlpha(0xFF000000 | titleAccent, alpha * 0.85F);
            g.fill(cx - halfLine - 2, lineY, cx - halfLine, lineY + 1, tipCol);
            g.fill(cx + halfLine, lineY, cx + halfLine + 2, lineY + 1, tipCol);
        }

        // Crisp italic subtitle ("Leader of the Yiga Clan") gently gliding into place beneath the line
        float subAlpha = Mth.clamp((t - 4.0F) / 10.0F, 0.0F, 1.0F) * fadeOut;
        if (subAlpha > 0.02F) {
            int subCol = withAlpha(0xFFF3EFE6, subAlpha);
            g.drawString(font, subtitleText, cx - subW / 2, lineY + 7 + (int) slideY, subCol, true);
        }
    }

    // ------------------------------------------------------------------ 2. BotW / TotK Lower-Screen Dialogue Box

    private static void renderDialogueBox(GuiGraphics g, Font font, float pt) {
        float t = dialogueElapsed + pt;
        float fadeIn = Mth.clamp(t / 6.0F, 0.0F, 1.0F);
        float fadeOut = Mth.clamp((dialogueDuration - t) / 10.0F, 0.0F, 1.0F);
        float alpha = Math.min(fadeIn, fadeOut);
        if (alpha <= 0.02F) {
            return;
        }

        int sw = g.guiWidth();
        int sh = g.guiHeight();
        int boxW = Math.min(sw - 32, 310);
        int padX = 14;
        int padY = 9;

        int revealLen = Math.min(dialogueFullText.length(), Math.max(1, (int) (t * 2.2F)));
        String shownStr = dialogueFullText.substring(0, revealLen);
        List<FormattedCharSequence> lines = font.split(Component.literal(shownStr), boxW - padX * 2);
        List<FormattedCharSequence> fullLines = font.split(Component.literal(dialogueFullText), boxW - padX * 2);
        int lineCount = Math.max(1, Math.min(3, fullLines.size()));

        int boxH = padY * 2 + lineCount * 11;
        int x0 = (sw - boxW) / 2;
        int y0 = sh - 72 - boxH;
        int x1 = x0 + boxW;
        int y1 = y0 + boxH;

        // Soft beveled BotW dark charcoal translucent dialogue card (rounded pixel corners!)
        int fillCol = withAlpha(0xFF131116, alpha * 0.78F);
        int borderCol = withAlpha(0xFF3E383A, alpha * 0.85F);
        int accentCol = withAlpha(0xFF000000 | dialogueAccent, alpha * 0.92F);

        g.fill(x0 + 2, y0, x1 - 2, y1, fillCol);
        g.fill(x0, y0 + 2, x0 + 2, y1 - 2, fillCol);
        g.fill(x1 - 2, y0 + 2, x1, y1 - 2, fillCol);
        // Thin clean perimeter trim + subtle colored top highlight
        g.fill(x0 + 2, y0, x1 - 2, y0 + 1, accentCol);
        g.fill(x0 + 2, y1 - 1, x1 - 2, y1, borderCol);
        g.fill(x0, y0 + 2, x0 + 1, y1 - 2, borderCol);
        g.fill(x1 - 1, y0 + 2, x1, y1 - 2, borderCol);

        // Floating BotW Speaker Nameplate Pill tucked on the top-left corner!
        int speakerW = font.width(dialogueSpeaker);
        int pillX0 = x0 + 10;
        int pillY0 = y0 - 11;
        int pillW = speakerW + 24;
        int pillH = 14;
        int pillBg = withAlpha(dialogueIsNavi ? 0xFF0E1B28 : 0xFF1F1014, alpha * 0.92F);
        g.fill(pillX0 + 1, pillY0, pillX0 + pillW - 1, pillY0 + pillH, pillBg);
        g.fill(pillX0, pillY0 + 1, pillX0 + pillW, pillY0 + pillH - 1, pillBg);
        g.fill(pillX0 + 1, pillY0, pillX0 + pillW - 1, pillY0 + 1, accentCol);
        g.fill(pillX0 + 1, pillY0 + pillH - 1, pillX0 + pillW - 1, pillY0 + pillH, borderCol);

        // Speaker emblem inside the floating nameplate pill (glowing Fairy wings for Navi, Yiga Eye for Kohga!)
        if (dialogueIsNavi) {
            drawMiniFairyEmblem(g, pillX0 + 5, pillY0 + 3, alpha, dialogueAccent);
        } else {
            drawMiniYigaEmblem(g, pillX0 + 5, pillY0 + 3, alpha);
        }

        int speakerCol = withAlpha(dialogueIsNavi ? 0xFFB8F2FF : 0xFFF6E7C8, alpha);
        g.drawString(font, dialogueSpeaker, pillX0 + 17, pillY0 + 3, speakerCol, true);

        // Typewriter dialogue lines cleanly wrapped inside the panel
        int textCol = withAlpha(0xFFF5F3EE, alpha);
        int ty = y0 + padY + 1;
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            g.drawString(font, lines.get(i), x0 + padX, ty + i * 11, textCol, true);
        }

        // Bouncing prompt triangle in the bottom-right corner once typing finishes!
        if (revealLen >= dialogueFullText.length()) {
            int bob = (int) Math.round(Math.sin(t * 0.35F) * 1.4F);
            int px = x1 - 11;
            int py = y1 - 8 + bob;
            int pipCol = withAlpha(dialogueIsNavi ? (0xFF000000 | dialogueAccent) : 0xFFFFC83C, alpha * 0.95F);
            g.fill(px, py, px + 5, py + 1, pipCol);
            g.fill(px + 1, py + 1, px + 4, py + 2, pipCol);
            g.fill(px + 2, py + 2, px + 3, py + 3, pipCol);
        }
    }

    private static void drawMiniFairyEmblem(GuiGraphics g, int x, int y, float alpha, int accentRgb) {
        int wing = withAlpha(0xFFD8F7FF, alpha * 0.92F);
        int orb = withAlpha(0xFF000000 | accentRgb, alpha);
        int core = withAlpha(0xFFFFFFFF, alpha);
        // 8x8 luminous miniature winged fairy icon
        g.fill(x, y + 1, x + 2, y + 4, wing); // Left upper wing
        g.fill(x + 6, y + 1, x + 8, y + 4, wing); // Right upper wing
        g.fill(x + 1, y + 5, x + 2, y + 7, wing); // Left lower wing
        g.fill(x + 6, y + 5, x + 7, y + 7, wing); // Right lower wing
        g.fill(x + 2, y + 2, x + 6, y + 6, orb); // Glowing fairy orb tinted by mood
        g.fill(x + 3, y + 3, x + 5, y + 5, core); // Bright white core
    }

    private static void drawMiniYigaEmblem(GuiGraphics g, int x, int y, float alpha) {
        int red = withAlpha(0xFFD9262E, alpha);
        int ivory = withAlpha(0xFFF7EED6, alpha);
        int gold = withAlpha(0xFFFFC83C, alpha);
        // 8x8 tiny iconic Inverted Yiga Eye sigil
        g.fill(x + 3, y, x + 5, y + 2, gold); // Top teardrop stem
        g.fill(x + 1, y + 2, x + 7, y + 5, ivory); // Almond eye sclera
        g.fill(x + 2, y + 3, x + 6, y + 4, red); // Crimson eye iris
        g.fill(x + 3, y + 3, x + 5, y + 4, gold); // Glowing pupil dot
        g.fill(x + 1, y + 6, x + 2, y + 7, red); // Left eyelash
        g.fill(x + 3, y + 6, x + 5, y + 8, red); // Center eyelash
        g.fill(x + 6, y + 6, x + 7, y + 7, red); // Right eyelash
    }

    private static int withAlpha(int argb, float alpha) {
        int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
        return (a << 24) | (argb & 0x00FFFFFF);
    }
}
