package me.PingVin735.junkmod.disorder.disorders;


import me.PingVin735.junkmod.disorder.IDisorder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Psychopathy implements IDisorder {
    @Override
    public String getId() {return "psychopathy";}

    // Act 1
    @Override
    public void onActionN1(Player player) {
        player.sendSystemMessage(Component.literal("Юзнул МГНОВЕННО"));
    }
    @Override public ActionType getN1ActionType() { return ActionType.INSTANT; }
    @Override public int getN1Cooldown() { return 0; }

    // Act 2
    @Override
    public void onHoldingReleaseN2(Player player, int chargeLevel) {
        player.sendSystemMessage(Component.literal("Юзнул Скейлинг: " + chargeLevel));
    }
    @Override public ActionType getN2ActionType() { return ActionType.HOLD; }
    @Override public HoldType getN2HoldType() { return HoldType.RELEASE_SCALED; }
    @Override public int getN2MaxHold() { return 20; }
    @Override public int getN2Cooldown() { return 40; }
    @Override
    public void onHoldingN2(Player player, int holdLevel) {
        player.sendSystemMessage(Component.literal("" + holdLevel));
        player.setDeltaMovement(player.getDeltaMovement().multiply(0.5, 1, 0.5));
    }

    // Act 2
    @Override
    public void onHoldingReleaseN3(Player player, int chargeLevel) {
        player.sendSystemMessage(Component.literal("Зарядил и Юзнул: " + chargeLevel));
    }
    @Override public ActionType getN3ActionType() { return ActionType.HOLD; }
    @Override public HoldType getN3HoldType() { return HoldType.RELEASE_FULL; }
    @Override public int getN3MaxHold() { return 100; }
    @Override public int getN3Cooldown() { return 40; }
    @Override
    public void onHoldingN3(Player player, int holdLevel) {
        player.sendSystemMessage(Component.literal("" + holdLevel));
        Level level = player.level();
        if (!level.isClientSide()){
            player.setDeltaMovement(player.getDeltaMovement().multiply(0.2, 1, 0.2));
        }
    }
}
