package net.bandit.hyrule_terrors.navi;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server packet sent when the player presses the Ask Navi ("Hey, Listen!") inspect keybind. */
public final class NaviInspectPacket {

    public static final ResourceLocation CHANNEL_ID = HyruleTerrorsMod.modResource("navi_inspect");

    private NaviInspectPacket() {}

    public static void sendToServer() {
        NetworkManager.sendToServer(CHANNEL_ID, new FriendlyByteBuf(Unpooled.buffer()));
    }
}
