package me.PingVin735.junkmod.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class PacketRegistration {

    public static void initialize(){
        //PayloadTypeRegistry.serverboundPlay().register(DisorderInteractionN1PacketC2S.TYPE, DisorderInteractionN1PacketC2S.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DisorderActionPacketC2S.TYPE, DisorderActionPacketC2S.CODEC);
    }
}
