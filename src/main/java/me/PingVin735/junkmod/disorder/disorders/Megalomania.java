package me.PingVin735.junkmod.disorder.disorders;

import me.PingVin735.junkmod.disorder.IDisorder;
import me.PingVin735.junkmod.disorder.PlayerDisorderState;
import me.PingVin735.junkmod.system.OwnerSystem;
import me.PingVin735.junkmod.system.VirtualProjectileSystem.ProjectileManager;
import me.PingVin735.junkmod.system.VirtualProjectileSystem.TrailRenderer;
import me.PingVin735.junkmod.system.VirtualProjectileSystem.VirtualProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;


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


    @Override public ActionType getN1ActionType() { return ActionType.INSTANT; }
    @Override public int getN1Cooldown() { return 60; }

    @Override
    public void onActionN1(Player player) {
        if (player.level() instanceof  ServerLevel serverLevel) {
            Vec3 look = player.getLookAngle();
            Vec3 start = player.getEyePosition().add(look.scale(0.5));
            Vec3 velocity = look.scale(1.5);

            TrailRenderer trailRenderer = (level, s, e) -> {
                double distance = s.distanceTo(e);
                int steps = Math.max(1, (int) (distance * 4));
                for (int i = 0; i <= steps; i++) {
                    Vec3 p = s.lerp(e, (double) i / steps);
                    level.sendParticles(ParticleTypes.HEART, p.x, p.y, p.z, 1, 0, 0, 0 ,0);
                }
            };

            VirtualProjectile projectile = new VirtualProjectile(start, velocity, player, 100)
                    .onBlockHit(((level, projectile1, hitResult) -> true))
                    .onEntityHit(((level, projectile1, hitResult) -> {
                        if (hitResult.getEntity() instanceof Mob mob) {
                            OwnerSystem.setOwner(mob, player);
                            return true;
                        }
                        return false;
                    }))
                    .setTrail(trailRenderer);

            ProjectileManager.spawn(serverLevel, projectile);
        }
    }
}
