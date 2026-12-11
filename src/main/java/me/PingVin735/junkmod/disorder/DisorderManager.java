package me.PingVin735.junkmod.disorder;


import me.PingVin735.junkmod.ModAttachment;
import me.PingVin735.junkmod.network.DisorderActionPacketC2S;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class DisorderManager {

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register((server -> {
            for (ServerPlayer player: server.getPlayerList().getPlayers()){
                // data init
                PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
                PlayerDisorderState state = PlayerDisorderState.of(player);
                String DisorderId = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
                IDisorder disorder = DisorderRegistry.getDisorder(DisorderId);

                data.tick();

                if(disorder != null){
                    disorder.onTick(player);
                    disorder.tickState(player, state);

                    if (data.isHolding()) {
                        int holdingButton = data.getHoldingButton();
                        int holdLevel = data.getHoldLevel();

                        IDisorder.HoldType holdType = switch (holdingButton) {
                            case 1 -> disorder.getN1HoldType();
                            case 2 -> disorder.getN2HoldType();
                            case 3 -> disorder.getN3HoldType();
                            default -> null;
                        };

                        switch (holdType) {
                            case WHILE_HOLDING -> {
                                if (disorder.cannotUse(player, state, holdingButton)){
                                    data.resetHolding();
                                } else {
                                    int pulse = switch (holdingButton) {
                                        case 1 -> disorder.getHoldPulseN1();
                                        case 2 -> disorder.getHoldPulseN2();
                                        case 3 -> disorder.getHoldPulseN3();
                                        default -> 1;
                                    };
                                    if (data.getHoldLevel() % pulse == 0) {
                                        switch (holdingButton) {
                                            case 1 -> disorder.onHoldingN1(player, holdLevel);
                                            case 2 -> disorder.onHoldingN2(player, holdLevel);
                                            case 3 -> disorder.onHoldingN3(player, holdLevel);
                                        }
                                        disorder.payCost(player, state, holdingButton, holdLevel);
                                    }
                                }
                            }
                            default -> {
                                int pulse = switch (holdingButton) {
                                    case 1 -> disorder.getHoldPulseN1();
                                    case 2 -> disorder.getHoldPulseN2();
                                    case 3 -> disorder.getHoldPulseN3();
                                    default -> 1;
                                };
                                if (data.getHoldLevel() % pulse == 0) {
                                    switch (holdingButton) {
                                        case 1 -> disorder.onHoldingN1(player, holdLevel);
                                        case 2 -> disorder.onHoldingN2(player, holdLevel);
                                        case 3 -> disorder.onHoldingN3(player, holdLevel);
                                    }
                                }
                            }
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
            data.resetHolding();
        });


        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PlayerDisorderData oldData = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
            CompoundTag oldTag = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_STATE);
            String oldDisorderID = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);


            PlayerDisorderData newData = new PlayerDisorderData(
                    oldData.isHolding(),
                    oldData.getHoldLevel(),
                    oldData.getMaxHold(),
                    oldData.getHoldingButton()
            );

            newData.resetHolding();

            CompoundTag newTag = oldTag.copy();

            newPlayer.setAttached(ModAttachment.PLAYER_DISORDER_DATA, newData);
            newPlayer.setAttached(ModAttachment.PLAYER_DISORDER_STATE, newTag);
            newPlayer.setAttached(ModAttachment.PLAYER_DISORDER_ID, oldDisorderID);
        });

    }

    private static void handleActionStart(ServerPlayer player, int button){
        PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
        PlayerDisorderState state = PlayerDisorderState.of(player);
        String disorderId = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
        IDisorder disorder = DisorderRegistry.getDisorder(disorderId);

        if (disorder == null) return;

        if (data.isHolding()) return;

        if (disorder.cannotUse(player, state, button)) {return;}

        IDisorder.ActionType actionType = switch (button) {
            case 1 -> disorder.getN1ActionType();
            case 2 -> disorder.getN2ActionType();
            case 3 -> disorder.getN3ActionType();
            default -> null;
        };


        switch (actionType){
            case HOLD -> {
                data.setHolding(true);
                switch (button){
                    case 1 -> data.setMaxHold(disorder.getN1MaxHold());
                    case 2 -> data.setMaxHold(disorder.getN2MaxHold());
                    case 3 -> data.setMaxHold(disorder.getN3MaxHold());
                }
                data.setHoldingButton(button);
                data.setHoldLevel(0);
            }
            case INSTANT -> {
                executeAction(player, disorder, button, 0);
                disorder.payCost(player, state, button, 0);
            }
            case null -> {}
        }

    }


    private static void handleActionStop(ServerPlayer player, int button){
        PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
        PlayerDisorderState state = PlayerDisorderState.of(player);

        if (data.isHolding() && data.getHoldingButton() == button) {
            String disorderId = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
            IDisorder disorder = DisorderRegistry.getDisorder(disorderId);

            if (disorder != null) {
                IDisorder.HoldType holdType = switch (button) {
                    case 1 -> disorder.getN1HoldType();
                    case 2 -> disorder.getN2HoldType();
                    case 3 -> disorder.getN3HoldType();
                    default -> null;
                };

                int maxHold = switch (button) {
                    case 1 -> disorder.getN1MaxHold();
                    case 2 -> disorder.getN2MaxHold();
                    case 3 -> disorder.getN3MaxHold();
                    default -> 0;
                };

                int holdLevel = data.getHoldLevel();

                if (holdType == IDisorder.HoldType.RELEASE_FULL && holdLevel >= maxHold) {
                    executeAction(player, disorder, button, holdLevel);
                    disorder.payCost(player, state, button, holdLevel);
                }
               else if (holdType == IDisorder.HoldType.RELEASE_SCALED) {
                    executeAction(player, disorder, button, holdLevel);
                    disorder.payCost(player, state, button, holdLevel);
                }
               else if (holdType == IDisorder.HoldType.WHILE_HOLDING && data.getHoldingButton() == button) {
                   data.resetHolding();
                }
            }
            data.resetHolding();
        }
    }

    private static void executeAction(ServerPlayer player, IDisorder disorder, int button, int chargeLevel){
        switch (button) {
            case 1 -> {
                if (disorder.getN1ActionType() == IDisorder.ActionType.HOLD) disorder.onHoldingReleaseN1(player, chargeLevel);
                else disorder.onActionN1(player);
            }
            case 2 -> {
                if (disorder.getN2ActionType() == IDisorder.ActionType.HOLD) disorder.onHoldingReleaseN2(player, chargeLevel);
                else disorder.onActionN2(player);
            }
            case 3 -> {
                if (disorder.getN3ActionType() == IDisorder.ActionType.HOLD) disorder.onHoldingReleaseN3(player, chargeLevel);
                else disorder.onActionN3(player);
            }
        }
    }

    public static boolean setDisorger(Player player, String id) {
        boolean isNone = id == null || id.equals("none");
        IDisorder disorder = DisorderRegistry.getDisorder(id);

        if (!isNone && disorder == null) return false;

        String current_disorder = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
        if (current_disorder.equals(id)) return false;

        PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
        data.resetHolding();


        player.setAttached(ModAttachment.PLAYER_DISORDER_ID, isNone ? "none" : id);
        if (!isNone) disorder.initState(player, PlayerDisorderState.of(player));
        return true;
    }
}
