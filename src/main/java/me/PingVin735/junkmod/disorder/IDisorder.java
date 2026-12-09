package me.PingVin735.junkmod.disorder;


import net.minecraft.world.entity.player.Player;

public interface IDisorder {
    String getId();


    default String k(String key) { return getId() + "_" + key; }
    enum ActionType {
        INSTANT,
        CHARGED,
        SUSTAINED
    }

    enum ChargeType {
        MUST_BE_FULL,
        SCALING
    }

    default String cdKey(int button) { return k("cd" + button); }
    default void tickCooldowns(PlayerDisorderState state) {
        for (int button = 1; button <= 3; button++) {
            String key = cdKey(button);
            int cd = state.getInt(key, 0);
            if (cd > 0) state.setInt(key, cd - 1);
        }
    }

    default void initState(Player player, PlayerDisorderState state) {}
    default void tickState(Player player, PlayerDisorderState state) {}
    default boolean canUse(Player player, PlayerDisorderState state, int button) { return true; }
    default void payCost(Player player, PlayerDisorderState state, int button, int heldingTicks) {}
    default boolean canSustain(Player player, PlayerDisorderState state, int button) { return true; }





    default void onTick(Player player) {};
    // Instant Actions
    default void onActionN1(Player player) {}
    default void onActionN2(Player player) {}
    default void onActionN3(Player player) {}
    //Charged Actions
    default void onChargedActionN1(Player player, int chargeLevel) {}
    default void onChargedActionN2(Player player, int chargeLevel) {}
    default void onChargedActionN3(Player player, int chargeLevel) {}
    // Action Type
    default ActionType getN1ActionType() { return ActionType.INSTANT; }
    default ActionType getN2ActionType() { return ActionType.INSTANT; }
    default ActionType getN3ActionType() { return ActionType.INSTANT; }

    // Charge Type
    default ChargeType getN1ChargeType() { return  ChargeType.SCALING; }
    default ChargeType getN2ChargeType() { return  ChargeType.SCALING; }
    default ChargeType getN3ChargeType() { return  ChargeType.SCALING; }

    // Actions Max Charges
    default int getN1MaxCharge() { return 0; }
    default int getN2MaxCharge() { return 0; }
    default int getN3MaxCharge() { return 0; }
    // Charging Ticks
    default void onChargingN1(Player player, int chargeLevel) {}
    default void onChargingN2(Player player, int chargeLevel) {}
    default void onChargingN3(Player player, int chargeLevel) {}
    // Cooldowns
    default int getN1Cooldown() { return 0; }
    default int getN2Cooldown() { return 0; }
    default int getN3Cooldown() { return 0; }
    // Sustain data
    default void onSustainingN1(Player player, PlayerDisorderState state, int tickHeld) {}
    default void onSustainingN2(Player player, PlayerDisorderState state, int tickHeld) {}
    default void onSustainingN3(Player player, PlayerDisorderState state, int tickHeld) {}

    default int getSustainCostN1() { return 0; }
    default int getSustainCostN2() { return 0; }
    default int getSustainCostN3() { return 0; }

    default int getSustainPulseN1() { return 1; }
    default int getSustainPulseN2() { return 1; }
    default int getSustainPulseN3() { return 1; }

}