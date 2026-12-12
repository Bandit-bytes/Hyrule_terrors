package net.bandit.hyrule_terrors.kohga;

import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

public final class KohgaHudManager {

    private KohgaHudManager() {}

    public static void init() {
        if (Platform.getEnvironment() == Env.SERVER) {
            NetworkManager.registerS2CPayloadType(KohgaHudPacket.TYPE, KohgaHudPacket.STREAM_CODEC);
        }
        EnvExecutor.runInEnv(Env.CLIENT, () -> KohgaHudOverlay::registerNetworking);
    }

    public static void sendTitleCard(
        ServerLevel level,
        AABB area,
        String titleKey,
        String subtitleKey,
        int durationTicks
    ) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (cfg != null && !cfg.kohgaDialogue) {
            return;
        }
        sendBossTitleCard(level, area, titleKey, subtitleKey, durationTicks, 0xD92B34);
    }

    public static void sendBossTitleCard(
        ServerLevel level,
        AABB area,
        String titleKey,
        String subtitleKey,
        int durationTicks,
        int accentRgb
    ) {
        KohgaHudPacket packet = new KohgaHudPacket(
            KohgaHudPacket.KIND_TITLE_CARD,
            titleKey,
            subtitleKey,
            durationTicks,
            accentRgb
        );
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, area)) {
            NetworkManager.sendToPlayer(player, packet);
        }
    }

    public static void sendDialogue(
        ServerLevel level,
        AABB area,
        String lineKey,
        int durationTicks,
        int accentRgb
    ) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (cfg != null && !cfg.kohgaDialogue) {
            return;
        }
        KohgaHudPacket packet = new KohgaHudPacket(
            KohgaHudPacket.KIND_DIALOGUE,
            lineKey,
            "entity.hyrule_terrors.master_kohga",
            durationTicks,
            accentRgb
        );
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, area)) {
            NetworkManager.sendToPlayer(player, packet);
        }
    }

    public static void sendDialogueToPlayer(
        ServerPlayer player,
        String lineKey,
        int durationTicks,
        int accentRgb
    ) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (cfg != null && !cfg.kohgaDialogue) {
            return;
        }
        NetworkManager.sendToPlayer(
            player,
            new KohgaHudPacket(
                KohgaHudPacket.KIND_DIALOGUE,
                lineKey,
                "entity.hyrule_terrors.master_kohga",
                durationTicks,
                accentRgb
            )
        );
    }

    public static void sendNaviDialogue(ServerPlayer player, String lineKey, int durationTicks, int accentRgb) {
        NetworkManager.sendToPlayer(
            player,
            new KohgaHudPacket(
                KohgaHudPacket.KIND_NAVI_DIALOGUE,
                lineKey,
                "entity.hyrule_terrors.navi",
                durationTicks,
                accentRgb
            )
        );
    }
}
