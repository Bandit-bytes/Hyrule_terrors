package net.bandit.hyrule_terrors.ocarina;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server packet broadcast whenever the player plays an individual Ocarina note live. */
public final class OcarinaNotePacket {

    public static final ResourceLocation CHANNEL_ID = HyruleTerrorsMod.modResource("ocarina_note");

    private OcarinaNotePacket() {}

    public static void sendToServer(int noteId) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeVarInt(noteId);
        NetworkManager.sendToServer(CHANNEL_ID, buf);
    }

    public static int readNoteId(FriendlyByteBuf buf) {
        return buf.readVarInt();
    }
}
