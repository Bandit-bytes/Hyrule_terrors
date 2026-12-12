package net.bandit.hyrule_terrors.ocarina;

import dev.architectury.networking.NetworkManager;
import net.minecraft.client.Minecraft;

public final class OcarinaClient {

    private OcarinaClient() {}

    public static void registerNetworking() {
        NetworkManager.registerReceiver(
            NetworkManager.Side.S2C,
            OcarinaOpenScreenPacket.TYPE,
            OcarinaOpenScreenPacket.STREAM_CODEC,
            (packet, context) -> context.queue(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.setScreen(new OcarinaScreen(packet));
                }
            })
        );
    }
}
