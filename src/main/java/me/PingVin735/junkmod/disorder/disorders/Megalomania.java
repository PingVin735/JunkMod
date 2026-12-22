package me.PingVin735.junkmod.disorder.disorders;

import me.PingVin735.junkmod.disorder.IDisorder;
import me.PingVin735.junkmod.disorder.PlayerDisorderState;
import me.PingVin735.junkmod.system.OwnerSystem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;


public class Megalomania implements IDisorder {
    @Override
    public String getId() {
        return "megalomania";
    }

    @Override
    public boolean cannotUse(Player player, PlayerDisorderState state, int button) {
        return state.getInt(cdKey(button), 0) > 0;
    }

    @Override
    public void payCost(Player player, PlayerDisorderState state, int button, int heldingTicks) {
        state.setInt(cdKey(button), switch (button) {
            case 1 -> getN1Cooldown();
            case 2 -> getN2Cooldown();
            case 3 -> getN3Cooldown();
            default -> 0;
        });
    }

    @Override
    public void tickState(Player player, PlayerDisorderState state) {
        tickCooldowns(state);
    }

    @Override
    public void onHoldingReleaseN1(Player player, int holdLevel) {
        if (!(player.level() instanceof ServerLevel level)) return;
        for (Mob mob : level.getNearbyEntities(Mob.class,
                TargetingConditions.forNonCombat().range(3.0),
                player,
                new AABB(player.blockPosition()).inflate(1))) {
            OwnerSystem.setOwner(mob, player);
        }
    }
    @Override public ActionType getN1ActionType() { return ActionType.HOLD; }
    @Override public HoldType getN1HoldType() { return HoldType.RELEASE_FULL; }
    @Override public int getN1MaxHold() { return 20; }
    @Override public int getN1Cooldown() { return 100; }
    @Override
    public void onHoldingN1(Player player, int holdLevel) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (holdLevel == getN1MaxHold()) {
            level.sendParticles(ParticleTypes.HEART, true, true, player.getX(), player.getY() + 1.7, player.getZ(), 10, 0, 0, 0, 1);
        }
    }
}
