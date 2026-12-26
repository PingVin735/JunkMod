package me.PingVin735.junkmod.system.VirtualProjectileSystem;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

@FunctionalInterface
public interface TrailRenderer {
    void render(ServerLevel level, Vec3 start, Vec3 end);
}
