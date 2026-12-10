package net.bandit.hyrule_terrors.navi;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Configurable client-side Ask Navi ("Hey, Listen!") inspect keybind (defaults to {@code N}). */
public final class NaviClient {

    public static final KeyMapping INSPECT_KEY = new KeyMapping(
        "key.hyrule_terrors.ask_navi",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_N,
        "key.categories.hyrule_terrors"
    );

    private NaviClient() {}

    public static void initClient() {
        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            if (minecraft.player == null || minecraft.screen != null) {
                return;
            }
            while (INSPECT_KEY.consumeClick()) {
                NetworkManager.sendToServer(NaviInspectPacket.INSTANCE);
            }
        });
    }
}
