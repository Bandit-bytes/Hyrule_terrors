package net.bandit.hyrule_terrors.kohga;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * S2C HUD presentation packet for Master Kohga's cinematic BotW/TotK boss intro title card and lower-screen dialogue
 * box (replaces chat messages during the boss encounter).
 */
public record KohgaHudPacket(
    int kind,
    String primaryKey,
    String secondaryKey,
    int durationTicks,
    int accentRgb
) {

    public static final int KIND_TITLE_CARD = 0;

    public static final int KIND_DIALOGUE = 1;

    public static final int KIND_NAVI_DIALOGUE = 2;

    public static final ResourceLocation CHANNEL_ID = HyruleTerrorsMod.modResource("kohga_hud");

    public static void sendToPlayer(ServerPlayer player, KohgaHudPacket packet) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeVarInt(packet.kind);
        buf.writeUtf(packet.primaryKey);
        buf.writeUtf(packet.secondaryKey);
        buf.writeVarInt(packet.durationTicks);
        buf.writeInt(packet.accentRgb);
        NetworkManager.sendToPlayer(player, CHANNEL_ID, buf);
    }

    public static KohgaHudPacket read(FriendlyByteBuf buf) {
        int kind = buf.readVarInt();
        String primary = buf.readUtf();
        String secondary = buf.readUtf();
        int duration = buf.readVarInt();
        int accent = buf.readInt();
        return new KohgaHudPacket(kind, primary, secondary, duration, accent);
    }
}
