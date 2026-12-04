package net.bandit.hyrule_terrors.bloodmoon;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BloodMoonSyncPacket(boolean active) implements CustomPacketPayload {

    public static final Type<BloodMoonSyncPacket> TYPE = new Type<>(HyruleTerrorsMod.modResource("blood_moon_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BloodMoonSyncPacket> STREAM_CODEC =
        StreamCodec.composite(ByteBufCodecs.BOOL, BloodMoonSyncPacket::active, BloodMoonSyncPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
