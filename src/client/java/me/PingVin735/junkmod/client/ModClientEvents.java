package me.PingVin735.junkmod.client;

import me.PingVin735.junkmod.client.network.ClientPacketSender;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ModClientEvents {
    private static boolean wasKey1Pressed = false;

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register((client -> {
//            if (client.player == null) return;
//            boolean isKeyDown = ModKeybinds.DISORDER_ACTION_N1.isDown();
//
//            while (ModKeybinds.DISORDER_ACTION_N1.consumeClick()){
//                ClientPacketSender.sendDisorderInteractionN1PacketC2S();
//                //DisorderInteractionN1PacketC2S.send();
//            }


        }));
    }
}
