package me.PingVin735.junkmod.disorder;


import net.minecraft.world.entity.player.Player;

public interface IDisorder {
    String getId();
    default void onTick(Player player) {};
    default void onInteractionN1(Player player) {}
    default void onUseItem(Player player) {}
}