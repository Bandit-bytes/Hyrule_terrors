package net.bandit.hyrule_terrors.ocarina;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server packet sent when the player completes one of the 4 canonical Ocarina melodies. */
public final class OcarinaPlaySongPacket {

    public static final ResourceLocation CHANNEL_ID = HyruleTerrorsMod.modResource("ocarina_play_song");

    private OcarinaPlaySongPacket() {}

    public static void sendToServer(int songId) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeVarInt(songId);
        NetworkManager.sendToServer(CHANNEL_ID, buf);
    }

    public static int readSongId(FriendlyByteBuf buf) {
        return buf.readVarInt();
    }
}
