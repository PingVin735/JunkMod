package me.PingVin735.junkmod.disorder;


import me.PingVin735.junkmod.ModAttachment;
import me.PingVin735.junkmod.network.DisorderActionPacketC2S;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class DisorderManager {

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register((server -> {
            for (ServerPlayer player: server.getPlayerList().getPlayers()){
                PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);

                data.tick();

                String DisorderId = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
                IDisorder disorder = DisorderRegistry.getID(DisorderId);
                if(disorder != null){
                    disorder.onTick(player);

                    if (data.isCharging()) {
                        int button = data.getChargingButton();
                        int chargeLevel = data.getChargeLevel();
                        switch (button) {
                            case 1 -> disorder.onChargingN1(player, chargeLevel);
                            case 2 -> disorder.onChargingN2(player, chargeLevel);
                            case 3 -> disorder.onChargingN3(player, chargeLevel);
                        }
                    }

                }
            }
        }));

        ServerPlayNetworking.registerGlobalReceiver(DisorderActionPacketC2S.TYPE, ((payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                int button = payload.buttonNumber();
                boolean isHolding = payload.isHolding();

                if (isHolding){
                    handleActionStart(player, button);
                }
                else {
                    handleActionStop(player, button);
                }

            });
        }));


        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            PlayerDisorderData data = handler.player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
            data.resetCharge();
        });


        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PlayerDisorderData oldData = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
            String oldDisorderID = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);


            PlayerDisorderData newData = new PlayerDisorderData(
                    oldData.getCooldownN1(),
                    oldData.getCooldownN2(),
                    oldData.getCooldownN3(),
                    oldData.isCharging(),
                    oldData.getChargeLevel(),
                    oldData.getMaxCharge(),
                    oldData.getChargingButton()
            );
            newData.resetCharge();

            newPlayer.setAttached(ModAttachment.PLAYER_DISORDER_DATA, newData);
            newPlayer.setAttached(ModAttachment.PLAYER_DISORDER_ID, oldDisorderID);
        });

    }

    private static void handleActionStart(ServerPlayer player, int button){
        PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
        String disorderId = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
        IDisorder disorder = DisorderRegistry.getID(disorderId);

        if (disorder == null) return;

        int currentCooldown = switch (button) {
            case 1 -> data.getCooldownN1();
            case 2 -> data.getCooldownN2();
            case 3 -> data.getCooldownN3();
            default -> 0;
        };

        if (currentCooldown > 0) {
            player.sendSystemMessage(Component.literal("Способность на перезарядке, бро!"), true);
            return;
        }

        IDisorder.ActionType actionType = switch (button) {
            case 1 -> disorder.getN1ActionType();
            case 2 -> disorder.getN2ActionType();
            case 3 -> disorder.getN3ActionType();
            default -> null;
        };

        if (actionType == IDisorder.ActionType.CHARGED) {
            data.setCharging(true);
            switch (button){
                case 1 -> data.setMaxCharge(disorder.getN1MaxCharge());
                case 2 -> data.setMaxCharge(disorder.getN2MaxCharge());
                case 3 -> data.setMaxCharge(disorder.getN3MaxCharge());
            }
            data.setChargingButton(button);
            data.setChargeLevel(0);
        } else {
            executeAction(player, disorder, button, 0);
            applyCooldown(data, disorder, button);
        }
    }

    private static void handleActionStop(ServerPlayer player, int button){
        PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);

        if (data.isCharging() && data.getChargingButton() == button) {
            String disorderId = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
            IDisorder disorder = DisorderRegistry.getID(disorderId);

            if (disorder != null) {
                IDisorder.ChargeType chargeType = switch (button) {
                    case 1 -> disorder.getN1ChargeType();
                    case 2 -> disorder.getN2ChargeType();
                    case 3 -> disorder.getN3ChargeType();
                    default -> null;
                };

                int maxCharge = switch (button) {
                    case 1 -> disorder.getN1MaxCharge();
                    case 2 -> disorder.getN2MaxCharge();
                    case 3 -> disorder.getN3MaxCharge();
                    default -> 0;
                };

                int chargeLevel = data.getChargeLevel();

                if (chargeType == IDisorder.ChargeType.MUST_BE_FULL && chargeLevel >= maxCharge) {
                    executeAction(player, disorder, button, chargeLevel);
                    applyCooldown(data, disorder, button);
                }
               else if (chargeType == IDisorder.ChargeType.SCALING) {
                    executeAction(player, disorder, button, chargeLevel);
                    applyCooldown(data, disorder, button);
                }
            }
            data.resetCharge();
        }
    }

    private static void executeAction(ServerPlayer player, IDisorder disorder, int button, int chargeLevel){
        switch (button) {
            case 1 -> {
                if (disorder.getN1ActionType() == IDisorder.ActionType.CHARGED) disorder.onActionN1Charged(player, chargeLevel);
                else disorder.onActionN1(player);
            }
            case 2 -> {
                if (disorder.getN2ActionType() == IDisorder.ActionType.CHARGED) disorder.onActionN2Charged(player, chargeLevel);
                else disorder.onActionN2(player);
            }
            case 3 -> {
                if (disorder.getN3ActionType() == IDisorder.ActionType.CHARGED) disorder.onActionN3Charged(player, chargeLevel);
                else disorder.onActionN3(player);
            }
        }
    }

    private static void applyCooldown(PlayerDisorderData data, IDisorder disorder, int button) {
        switch (button) {
            case 1 -> data.setCooldownN1(disorder.getN1Cooldown());
            case 2 -> data.setCooldownN2(disorder.getN2Cooldown());
            case 3 -> data.setCooldownN3(disorder.getN3Cooldown());
        }
    }
}
