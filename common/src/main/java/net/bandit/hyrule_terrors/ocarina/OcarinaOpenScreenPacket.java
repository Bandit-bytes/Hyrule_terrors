package net.bandit.hyrule_terrors.ocarina;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-client packet opening the interactive Ocarina of Time Musical Staff HUD with live synced cooldown seconds
 * for each of the 4 melodies.
 */
public record OcarinaOpenScreenPacket(
    int lullabyRemainingSec,
    int sunsRemainingSec,
    int stormsRemainingSec,
    int soaringRemainingSec,
    int worldSongsMode
) implements CustomPacketPayload {

    public static final Type<OcarinaOpenScreenPacket> TYPE = new Type<>(
        HyruleTerrorsMod.modResource("ocarina_open_screen")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, OcarinaOpenScreenPacket> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            OcarinaOpenScreenPacket::lullabyRemainingSec,
            ByteBufCodecs.VAR_INT,
            OcarinaOpenScreenPacket::sunsRemainingSec,
            ByteBufCodecs.VAR_INT,
            OcarinaOpenScreenPacket::stormsRemainingSec,
            ByteBufCodecs.VAR_INT,
            OcarinaOpenScreenPacket::soaringRemainingSec,
            ByteBufCodecs.VAR_INT,
            OcarinaOpenScreenPacket::worldSongsMode,
            OcarinaOpenScreenPacket::new
        );

    public int remainingSeconds(OcarinaSong song) {
        return switch (song) {
            case ZELDAS_LULLABY -> lullabyRemainingSec;
            case SUNS_SONG -> sunsRemainingSec;
            case SONG_OF_STORMS -> stormsRemainingSec;
            case SONG_OF_SOARING -> soaringRemainingSec;
        };
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
