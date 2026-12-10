package net.bandit.hyrule_terrors.ocarina;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client-to-server packet broadcast whenever the player plays an individual Ocarina note live. */
public record OcarinaNotePacket(int noteId) implements CustomPacketPayload {

    public static final Type<OcarinaNotePacket> TYPE = new Type<>(HyruleTerrorsMod.modResource("ocarina_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OcarinaNotePacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        OcarinaNotePacket::noteId,
        OcarinaNotePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
