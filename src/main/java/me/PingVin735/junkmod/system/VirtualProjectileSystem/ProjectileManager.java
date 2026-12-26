package me.PingVin735.junkmod.system.VirtualProjectileSystem;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjectileManager {

    private static final Map<ResourceKey<Level>, List<VirtualProjectile>> PROJECTILES = new HashMap<>();

    public static void spawn(ServerLevel level, VirtualProjectile projectile) {
        PROJECTILES.computeIfAbsent(level.dimension(), k -> new ArrayList<>()).add(projectile);
    }

    public static void initialize() {
        ServerTickEvents.END_LEVEL_TICK.register( level -> {
            List<VirtualProjectile> list = PROJECTILES.get(level.dimension());
            if (list == null || list.isEmpty()) return;

            list.removeIf(projectile -> projectile.tick(level));
        });

        ServerLevelEvents.UNLOAD.register(((server, level) -> PROJECTILES.remove(level.dimension())));

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PROJECTILES.clear());
    }


}
