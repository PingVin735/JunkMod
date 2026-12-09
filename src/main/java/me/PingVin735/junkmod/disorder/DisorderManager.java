package me.PingVin735.junkmod.disorder;


import me.PingVin735.junkmod.ModAttachment;
import me.PingVin735.junkmod.network.DisorderActionPacketC2S;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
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

                    if (data.isCharging()) {
                        int chargingButton = data.getChargingButton();
                        int chargeLevel = data.getChargeLevel();
                        switch (chargingButton) {
                            case 1 -> disorder.onChargingN1(player, chargeLevel);
                            case 2 -> disorder.onChargingN2(player, chargeLevel);
                            case 3 -> disorder.onChargingN3(player, chargeLevel);
                        }
                    }

                    if (data.isSustaining()){
                        int sustainingButton = data.getSustainingButton();
                        if (!disorder.canSustain(player, state, sustainingButton)){
                            data.resetSustain();
                        } else {
                            int pulse = switch (sustainingButton) {
                                case 1 -> disorder.getSustainPulseN1();
                                case 2 -> disorder.getSustainPulseN2();
                                case 3 -> disorder.getSustainPulseN3();
                                default -> 1;
                            };
                            if (data.getSustainLevel() % pulse == 0) {
                                int sustainLevel = data.getSustainLevel();
                                switch (sustainingButton) {
                                    case 1 -> disorder.onSustainingN1(player, state, sustainLevel);
                                    case 2 -> disorder.onSustainingN2(player, state, sustainLevel);
                                    case 3 -> disorder.onSustainingN3(player, state, sustainLevel);
                                }
                                disorder.payCost(player, state, sustainingButton, sustainLevel);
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
            data.resetCharge();
            data.resetSustain();
        });


        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PlayerDisorderData oldData = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
            CompoundTag oldTag = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_STATE);
            String oldDisorderID = oldPlayer.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);


            PlayerDisorderData newData = new PlayerDisorderData(
                    oldData.isCharging(),
                    oldData.getChargeLevel(),
                    oldData.getMaxCharge(),
                    oldData.getChargingButton(),
                    oldData.isSustaining(),
                    oldData.getSustainLevel(),
                    oldData.getSustainingButton()

            );
            newData.resetCharge();
            newData.resetSustain();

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

        if (data.isCharging() || data.isSustaining()) return;

        if (!disorder.canUse(player, state, button)) {return;}

        IDisorder.ActionType actionType = switch (button) {
            case 1 -> disorder.getN1ActionType();
            case 2 -> disorder.getN2ActionType();
            case 3 -> disorder.getN3ActionType();
            default -> null;
        };

        switch (actionType){
            case CHARGED -> {
                data.setCharging(true);
                switch (button){
                    case 1 -> data.setMaxCharge(disorder.getN1MaxCharge());
                    case 2 -> data.setMaxCharge(disorder.getN2MaxCharge());
                    case 3 -> data.setMaxCharge(disorder.getN3MaxCharge());
                }
                data.setChargingButton(button);
                data.setChargeLevel(0);
            }
            case INSTANT -> {
                executeAction(player, disorder, button, 0);
                disorder.payCost(player, state, button, 0);
            }
            case SUSTAINED -> {
                data.setSustaining(true);
                data.setSustainingButton(button);
                data.setSustainLevel(0);
            }
            case null -> {}
        }

    }

    private static void handleActionStop(ServerPlayer player, int button){
        PlayerDisorderData data = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_DATA);
        PlayerDisorderState state = PlayerDisorderState.of(player);

        if (data.isCharging() && data.getChargingButton() == button) {
            String disorderId = player.getAttachedOrCreate(ModAttachment.PLAYER_DISORDER_ID);
            IDisorder disorder = DisorderRegistry.getDisorder(disorderId);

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
                    disorder.payCost(player, state, button, chargeLevel);
                }
               else if (chargeType == IDisorder.ChargeType.SCALING) {
                    executeAction(player, disorder, button, chargeLevel);
                    disorder.payCost(player, state, button, chargeLevel);
                }
            }
            data.resetCharge();
        }

        if (data.isSustaining() && data.getSustainingButton() == button) {
            data.resetSustain();
        }
    }

    private static void executeAction(ServerPlayer player, IDisorder disorder, int button, int chargeLevel){
        switch (button) {
            case 1 -> {
                if (disorder.getN1ActionType() == IDisorder.ActionType.CHARGED) disorder.onChargedActionN1(player, chargeLevel);
                else disorder.onActionN1(player);
            }
            case 2 -> {
                if (disorder.getN2ActionType() == IDisorder.ActionType.CHARGED) disorder.onChargedActionN2(player, chargeLevel);
                else disorder.onActionN2(player);
            }
            case 3 -> {
                if (disorder.getN3ActionType() == IDisorder.ActionType.CHARGED) disorder.onChargedActionN3(player, chargeLevel);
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
        data.resetCharge();
        data.resetSustain();


        player.setAttached(ModAttachment.PLAYER_DISORDER_ID, isNone ? "none" : id);
        if (!isNone) disorder.initState(player, PlayerDisorderState.of(player));
        return true;
    }
}
