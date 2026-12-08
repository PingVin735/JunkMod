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
    public void onActionN2Charged(Player player, int chargeLevel) {
        player.sendSystemMessage(Component.literal("Юзнул Скейлинг: " + chargeLevel));
    }
    @Override public ActionType getN2ActionType() { return ActionType.CHARGED; }
    @Override public ChargeType getN2ChargeType() { return ChargeType.SCALING; }
    @Override public int getN2MaxCharge() { return 20; }
    @Override public int getN2Cooldown() { return 40; }
    @Override
    public void onChargingN2(Player player, int chargeLevel) {
        player.sendSystemMessage(Component.literal("" + chargeLevel));
        player.setDeltaMovement(player.getDeltaMovement().multiply(0.5, 1, 0.5));
    }

    // Act 2
    @Override
    public void onActionN3Charged(Player player, int chargeLevel) {
        player.sendSystemMessage(Component.literal("Зарядил и Юзнул: " + chargeLevel));
    }
    @Override public ActionType getN3ActionType() { return ActionType.CHARGED; }
    @Override public ChargeType getN3ChargeType() { return ChargeType.MUST_BE_FULL; }
    @Override public int getN3MaxCharge() { return 100; }
    @Override public int getN3Cooldown() { return 40; }
    @Override
    public void onChargingN3(Player player, int chargeLevel) {
        player.sendSystemMessage(Component.literal("" + chargeLevel));
        Level level = player.level();
        if (!level.isClientSide()){
            player.setDeltaMovement(player.getDeltaMovement().multiply(0.2, 1, 0.2));
        }
    }
}
