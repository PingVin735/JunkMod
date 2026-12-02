package me.PingVin735.junkmod.network;

import me.PingVin735.junkmod.JunkMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public class DisorderInteractionN1PacketC2S implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "disorder_interaction_n1");

    public static final CustomPacketPayload.Type<DisorderInteractionN1PacketC2S> TYPE =
            new  CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, DisorderInteractionN1PacketC2S> CODEC =
        //StreamCodec.unit(new DisorderInteractionN1PacketC2S());
        StreamCodec.of((buf, packet) -> {},
                (buf) ->{return new DisorderInteractionN1PacketC2S();});

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
