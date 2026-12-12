package net.bandit.hyrule_terrors.fairy;

import net.minecraft.core.BlockPos;

import java.util.function.Consumer;

public final class GreatFairyMusicBridge {

    private static Consumer<BlockPos> fountainHeartbeat = pos -> {};

    private GreatFairyMusicBridge() {}

    public static void setHeartbeatHandler(Consumer<BlockPos> handler) {
        fountainHeartbeat = handler != null ? handler : pos -> {};
    }

    public static void notifyNearbyFountain(BlockPos pos) {
        fountainHeartbeat.accept(pos);
    }
}
