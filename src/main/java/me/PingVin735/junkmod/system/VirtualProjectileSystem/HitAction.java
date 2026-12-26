package me.PingVin735.junkmod.system.VirtualProjectileSystem;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.HitResult;

@FunctionalInterface
public interface HitAction<T extends HitResult> {

    boolean onHit(ServerLevel level, VirtualProjectile projectile, T hitResult);
}
