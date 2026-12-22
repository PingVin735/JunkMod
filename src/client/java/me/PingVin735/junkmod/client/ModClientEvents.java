package me.PingVin735.junkmod.client;

import me.PingVin735.junkmod.network.DisorderActionPacketC2S;
import me.PingVin735.junkmod.network.TestPossessInputPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec2;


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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            LocalPlayer player = client.player;
            if (player == null || !player.isSpectator()) return;

            if (client.getCameraEntity() instanceof Mob) {
                Vec2 move = player.input.getMoveVector();
                float forward = move.x;
                float strafe = move.y;
                boolean jumping = player.input.keyPresses.jump();
                boolean attack = client.options.keyAttack.isDown();
                boolean ability = client.options.keyUse.isDown();

                ClientPlayNetworking.send(new TestPossessInputPayload(
                        forward, strafe, jumping,
                        player.getYRot(), player.getXRot(),
                        attack, ability
                ));
            }
        });
    }
}