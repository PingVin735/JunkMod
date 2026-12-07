package me.PingVin735.junkmod.client;

import me.PingVin735.junkmod.network.DisorderActionPacketC2S;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ModClientEvents {

    private static boolean wasN1Pressed = false;
    private static boolean wasN2Pressed = false;
    private static boolean wasN3Pressed = false;

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            boolean isN1Pressed = ModKeybinds.DISORDER_ACTION_N1.isDown();
            if (isN1Pressed && !wasN1Pressed) {
                ClientPlayNetworking.send(new DisorderActionPacketC2S(1, true));
            } else if (!isN1Pressed && wasN1Pressed) {
                ClientPlayNetworking.send(new DisorderActionPacketC2S(1, false));
            }
            wasN1Pressed = isN1Pressed;

            boolean isN2Pressed = ModKeybinds.DISORDER_ACTION_N2.isDown();
            if (isN2Pressed && !wasN2Pressed) {
                ClientPlayNetworking.send(new DisorderActionPacketC2S(2, true));
            } else if (!isN2Pressed && wasN2Pressed) {
                ClientPlayNetworking.send(new DisorderActionPacketC2S(2, false));
            }
            wasN2Pressed = isN2Pressed;

            boolean isN3Pressed = ModKeybinds.DISORDER_ACTION_N3.isDown();
            if (isN3Pressed && !wasN3Pressed) {
                ClientPlayNetworking.send(new DisorderActionPacketC2S(3, true));
            } else if (!isN3Pressed && wasN3Pressed) {
                ClientPlayNetworking.send(new DisorderActionPacketC2S(3, false));
            }
            wasN3Pressed = isN3Pressed;
        });
    }
}