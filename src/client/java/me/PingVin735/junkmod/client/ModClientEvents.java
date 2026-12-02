package me.PingVin735.junkmod.client;

import me.PingVin735.junkmod.client.network.ClientPacketSender;
import me.PingVin735.junkmod.network.DisorderInteractionN1PacketC2S;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ModClientEvents {

    public static void initialize(){
        ClientTickEvents.END_CLIENT_TICK.register((client -> {
            while (ModKeybinds.DISORDER_INTERACTION_N1.consumeClick()){
                ClientPacketSender.sendDisorderInteractionN1PacketC2S();
                //DisorderInteractionN1PacketC2S.send();
            }
        }));
    }
}
