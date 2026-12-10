package net.bandit.hyrule_terrors.ocarina;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-to-client packet opening the interactive Ocarina of Time Musical Staff HUD with live synced cooldown seconds
 * for each of the 4 melodies.
 */
public record OcarinaOpenScreenPacket(
    int lullabyRemainingSec,
    int sunsRemainingSec,
    int stormsRemainingSec,
    int soaringRemainingSec,
    int worldSongsMode
) {

    public static final ResourceLocation CHANNEL_ID = HyruleTerrorsMod.modResource("ocarina_open_screen");

    public static void sendToPlayer(ServerPlayer player, OcarinaOpenScreenPacket packet) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeVarInt(packet.lullabyRemainingSec);
        buf.writeVarInt(packet.sunsRemainingSec);
        buf.writeVarInt(packet.stormsRemainingSec);
        buf.writeVarInt(packet.soaringRemainingSec);
        buf.writeVarInt(packet.worldSongsMode);
        NetworkManager.sendToPlayer(player, CHANNEL_ID, buf);
    }

    public static OcarinaOpenScreenPacket read(FriendlyByteBuf buf) {
        int lullaby = buf.readVarInt();
        int suns = buf.readVarInt();
        int storms = buf.readVarInt();
        int soaring = buf.readVarInt();
        int mode = buf.readVarInt();
        return new OcarinaOpenScreenPacket(lullaby, suns, storms, soaring, mode);
    }

    public int remainingSeconds(OcarinaSong song) {
        return switch (song) {
            case ZELDAS_LULLABY -> lullabyRemainingSec;
            case SUNS_SONG -> sunsRemainingSec;
            case SONG_OF_STORMS -> stormsRemainingSec;
            case SONG_OF_SOARING -> soaringRemainingSec;
        };
    }
}
