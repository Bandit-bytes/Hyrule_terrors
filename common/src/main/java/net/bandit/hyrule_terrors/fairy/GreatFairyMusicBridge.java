package net.bandit.hyrule_terrors.fairy;

import net.minecraft.core.BlockPos;

import java.util.function.Consumer;

/**
 * Server-safe bridge so {@link net.bandit.hyrule_terrors.block.entity.GreatFairyFountainBlockEntity} can notify the
 * client-only ambient music controller without loading client classes on dedicated servers.
 */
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
