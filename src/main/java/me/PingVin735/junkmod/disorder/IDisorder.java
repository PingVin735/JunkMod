package me.PingVin735.junkmod.disorder;


import net.minecraft.world.entity.player.Player;

public interface IDisorder {
    String getId();


    default String k(String key) { return getId() + "_" + key; }
    enum ActionType {
        INSTANT,
        HOLD
    }

    enum HoldType {
        RELEASE_FULL,
        RELEASE_SCALED,
        WHILE_HOLDING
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
    default boolean cannotUse(Player player, PlayerDisorderState state, int button) { return false; }
    default void payCost(Player player, PlayerDisorderState state, int button, int heldingTicks) {}





    default void onTick(Player player) {};
    // Instant Actions
    default void onActionN1(Player player) {}
    default void onActionN2(Player player) {}
    default void onActionN3(Player player) {}
    //Charged Actions
    default void onHoldingReleaseN1(Player player, int holdLevel) {}
    default void onHoldingReleaseN2(Player player, int holdLevel) {}
    default void onHoldingReleaseN3(Player player, int holdLevel) {}
    // Action Type
    default ActionType getN1ActionType() { return ActionType.INSTANT; }
    default ActionType getN2ActionType() { return ActionType.INSTANT; }
    default ActionType getN3ActionType() { return ActionType.INSTANT; }

    // Charge Type
    default HoldType getN1HoldType() { return  HoldType.RELEASE_SCALED; }
    default HoldType getN2HoldType() { return  HoldType.RELEASE_SCALED; }
    default HoldType getN3HoldType() { return  HoldType.RELEASE_SCALED; }

    // Actions Max Charges
    default int getN1MaxHold() { return 0; }
    default int getN2MaxHold() { return 0; }
    default int getN3MaxHold() { return 0; }
    // Charging Ticks
    default void onHoldingN1(Player player, int holdLevel) {}
    default void onHoldingN2(Player player, int holdLevel) {}
    default void onHoldingN3(Player player, int holdLevel) {}
    // Cooldowns
    default int getN1Cooldown() { return 0; }
    default int getN2Cooldown() { return 0; }
    default int getN3Cooldown() { return 0; }
    // Sustain data

    default int getHoldCostN1() { return 0; }
    default int getHoldCostN2() { return 0; }
    default int getHoldCostN3() { return 0; }

    default int getHoldPulseN1() { return 1; }
    default int getHoldPulseN2() { return 1; }
    default int getHoldPulseN3() { return 1; }

}