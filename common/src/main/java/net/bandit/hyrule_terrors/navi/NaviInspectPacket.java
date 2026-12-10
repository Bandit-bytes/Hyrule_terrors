package net.bandit.hyrule_terrors.navi;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client-to-server packet sent when the player presses the Ask Navi ("Hey, Listen!") inspect keybind. */
public record NaviInspectPacket() implements CustomPacketPayload {

    public static final NaviInspectPacket INSTANCE = new NaviInspectPacket();

    public static final Type<NaviInspectPacket> TYPE = new Type<>(HyruleTerrorsMod.modResource("navi_inspect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NaviInspectPacket> STREAM_CODEC = StreamCodec.unit(
        INSTANCE
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
