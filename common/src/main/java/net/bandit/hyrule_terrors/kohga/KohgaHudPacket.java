package net.bandit.hyrule_terrors.kohga;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C HUD presentation packet for Master Kohga's cinematic BotW/TotK boss intro title card and lower-screen dialogue
 * box (replaces chat messages during the boss encounter).
 */
public record KohgaHudPacket(
    int kind,
    String primaryKey,
    String secondaryKey,
    int durationTicks,
    int accentRgb
) implements CustomPacketPayload {

    public static final int KIND_TITLE_CARD = 0;

    public static final int KIND_DIALOGUE = 1;

    public static final int KIND_NAVI_DIALOGUE = 2;

    public static final Type<KohgaHudPacket> TYPE = new Type<>(HyruleTerrorsMod.modResource("kohga_hud"));

    public static final StreamCodec<RegistryFriendlyByteBuf, KohgaHudPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        KohgaHudPacket::kind,
        ByteBufCodecs.STRING_UTF8,
        KohgaHudPacket::primaryKey,
        ByteBufCodecs.STRING_UTF8,
        KohgaHudPacket::secondaryKey,
        ByteBufCodecs.VAR_INT,
        KohgaHudPacket::durationTicks,
        ByteBufCodecs.INT,
        KohgaHudPacket::accentRgb,
        KohgaHudPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
