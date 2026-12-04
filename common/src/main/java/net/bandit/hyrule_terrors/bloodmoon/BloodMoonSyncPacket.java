package net.bandit.hyrule_terrors.bloodmoon;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class BloodMoonSyncPacket {

    public static final ResourceLocation CHANNEL_ID = HyruleTerrorsMod.modResource("blood_moon_sync");

    private BloodMoonSyncPacket() {}

    public static void sendToPlayer(ServerPlayer player, boolean active) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBoolean(active);
        NetworkManager.sendToPlayer(player, CHANNEL_ID, buf);
    }
}
