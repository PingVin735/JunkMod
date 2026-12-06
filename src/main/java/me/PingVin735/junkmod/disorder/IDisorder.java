package me.PingVin735.junkmod.disorder;


import net.minecraft.world.entity.player.Player;

public interface IDisorder {
    String getId();

    default void onTick(Player player) {};

    default void onActionN1(Player player) {}
    default void onActionN2(Player player) {}
    default void onActionN3(Player player) {}

    default void onActionN1Charged(Player player, int chargeLevel) {}
    default void onActionN2Charged(Player player, int chargeLevel) {}
    default void onActionN3Charged(Player player, int chargeLevel) {}

    default boolean n1UsesCharge() { return false; }
    default boolean n2UsesCharge() { return false; }
    default boolean n3UsesCharge() { return false; }

    default int getCooldownN1() { return 0; }
    default int getCooldownN2() { return 0; }
    default int getCooldownN3() { return 0; }

}