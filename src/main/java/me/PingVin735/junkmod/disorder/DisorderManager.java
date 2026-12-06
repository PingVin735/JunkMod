package me.PingVin735.junkmod.disorder;


import me.PingVin735.junkmod.ModAttachment;
import me.PingVin735.junkmod.network.DisorderInteractionN1PacketC2S;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class DisorderManager {

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register((server -> {
            for (ServerPlayer player: server.getPlayerList().getPlayers()){
                String DisorderId = player.getAttached(ModAttachment.PLAYER_DISORDER_ID);
                IDisorder disorder = DisorderRegistry.get(DisorderId);
                if(disorder != null){
                    disorder.onTick(player);
                }
            }
        }));

        ServerPlayNetworking.registerGlobalReceiver(DisorderInteractionN1PacketC2S.TYPE, ((payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                String DisorderId = player.getAttached(ModAttachment.PLAYER_DISORDER_ID);
                IDisorder disorder = DisorderRegistry.get(DisorderId);
                if(disorder != null){
                    disorder.onInteractionN1(player);
                }
            });
        }));
    }
}
