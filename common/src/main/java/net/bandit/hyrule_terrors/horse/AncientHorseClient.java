package net.bandit.hyrule_terrors.horse;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.FriendlyByteBuf;
import org.lwjgl.glfw.GLFW;

/** Configurable client-side whistle keybind (defaults to {@code H}, rebindable in Controls → Hyrule Terrors). */
public final class AncientHorseClient {

    public static final KeyMapping SUMMON_KEY = new KeyMapping(
        "key.hyrule_terrors.summon_ancient_horse",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_H,
        "key.categories.hyrule_terrors"
    );

    private AncientHorseClient() {}

    public static void initClient() {
        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            if (minecraft.player == null || minecraft.screen != null) {
                return;
            }
            while (SUMMON_KEY.consumeClick()) {
                NetworkManager.sendToServer(
                    AncientHorseManager.SUMMON_CHANNEL_ID,
                    new FriendlyByteBuf(Unpooled.buffer())
                );
            }
        });
    }
}
