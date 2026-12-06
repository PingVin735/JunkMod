package me.PingVin735.junkmod.network;

import me.PingVin735.junkmod.JunkMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DisorderActionPacketC2S(int buttonNumber, boolean isHolding) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "disorder_action");
    public static final Type<DisorderActionPacketC2S> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, DisorderActionPacketC2S> CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            DisorderActionPacketC2S::buttonNumber,
            ByteBufCodecs.BOOL,
            DisorderActionPacketC2S::isHolding,
            DisorderActionPacketC2S::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}