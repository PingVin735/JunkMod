package me.PingVin735.junkmod.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import me.PingVin735.junkmod.network.DisorderInteractionN1PacketC2S;

public class ClientPacketSender {
    public static void sendDisorderInteractionN1PacketC2S(){
        ClientPlayNetworking.send(new DisorderInteractionN1PacketC2S());
    }
}
