package net.bandit.hyrule_terrors.horse;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client-to-server whistle trigger requesting the Ancient Saddle to teleport the player's bound steed. */
public record SummonAncientHorsePacket() implements CustomPacketPayload {

    public static final SummonAncientHorsePacket INSTANCE = new SummonAncientHorsePacket();

    public static final Type<SummonAncientHorsePacket> TYPE = new Type<>(
        HyruleTerrorsMod.modResource("summon_ancient_horse")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SummonAncientHorsePacket> STREAM_CODEC = StreamCodec.unit(
        INSTANCE
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
