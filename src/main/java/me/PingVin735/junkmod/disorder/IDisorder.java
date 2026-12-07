package me.PingVin735.junkmod.disorder;


import net.minecraft.world.entity.player.Player;

public interface IDisorder {
    String getId();

    enum ChargeType {
        MUST_BE_FULL,
        SCALING
    }

    enum ActionType {
        INSTANT,
        CHARGED
    }

    default void onTick(Player player) {};

    // Instant Actions
    default void onActionN1(Player player) {}
    default void onActionN2(Player player) {}
    default void onActionN3(Player player) {}
    //Charged Actions
    default void onActionN1Charged(Player player, int chargeLevel) {}
    default void onActionN2Charged(Player player, int chargeLevel) {}
    default void onActionN3Charged(Player player, int chargeLevel) {}
    // Action Type
//    default boolean n1UsesCharge() { return false; }
//    default boolean n2UsesCharge() { return false; }
//    default boolean n3UsesCharge() { return false; }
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

}