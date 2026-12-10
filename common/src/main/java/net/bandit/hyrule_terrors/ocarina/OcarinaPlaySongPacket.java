package net.bandit.hyrule_terrors.ocarina;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client-to-server packet sent when the player completes one of the 4 canonical Ocarina melodies. */
public record OcarinaPlaySongPacket(int songId) implements CustomPacketPayload {

    public static final Type<OcarinaPlaySongPacket> TYPE = new Type<>(
        HyruleTerrorsMod.modResource("ocarina_play_song")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, OcarinaPlaySongPacket> STREAM_CODEC =
        StreamCodec.composite(ByteBufCodecs.VAR_INT, OcarinaPlaySongPacket::songId, OcarinaPlaySongPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
