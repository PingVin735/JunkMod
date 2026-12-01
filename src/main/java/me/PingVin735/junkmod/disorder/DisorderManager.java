package me.PingVin735.junkmod.disorder;


import me.PingVin735.junkmod.ModAttachment;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

public class DisorderManager {

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register((server -> {
            for (ServerPlayer player: server.getPlayerList().getPlayers()){
                String DisorderId = player.getAttached(ModAttachment.PLAYER_DISORDER);
                IDisorder disorder = DisorderRegistry.get(DisorderId);
                if(disorder != null){
                    disorder.onTick(player);
                }
            }
        }));
    }
}
