package me.PingVin735.junkmod.system.VirtualProjectileSystem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VirtualProjectile {
    private Vec3 pos;
    private Vec3 velocity;
    private final Entity owner;
    private int age = 0;
    private int maxAge;

    private final Set<UUID> hitEntities = new HashSet<>();

    private HitAction<EntityHitResult> entityHitAction = (level, projectile, hitResult) -> true;
    private HitAction<BlockHitResult> blockHitAction = (level, projectile, hitResult) -> true;

    private TrailRenderer trailRenderer = (level, start, end) -> {
        double distance = start.distanceTo(end);
        int steps = Math.max(1, (int) (distance * 4));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = start.lerp(end, (double) i / steps);
            level.sendParticles(ParticleTypes.POOF, p.x, p.y, p.z, 1, 0, 0, 0 ,0);
        }
    };

    public VirtualProjectile(Vec3 startPos, Vec3 velocity, Entity owner, int maxAge) {
        this.pos = startPos;
        this.velocity = velocity;
        this.owner = owner;
        this.maxAge = maxAge;
    }

    public VirtualProjectile onEntityHit(HitAction<EntityHitResult> action) {
        this.entityHitAction = action;
        return this;
    }

    public VirtualProjectile onBlockHit(HitAction<BlockHitResult> action) {
        this.blockHitAction = action;
        return this;
    }

    public VirtualProjectile setTrail(TrailRenderer renderer) {
        this.trailRenderer = renderer;
        return this;
    }

    public boolean tick(ServerLevel level) {
        if (++age > maxAge) return true;
        Vec3 nextPos = pos.add(velocity);
        BlockHitResult blockHit = level.clip(new ClipContext(
                pos,
                nextPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                owner
        ));
        Vec3 endPos = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : nextPos;

        AABB searchBox = new AABB(pos, endPos).inflate(0.5);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                owner,
                pos,
                endPos,
                searchBox,
                (Entity entity) -> !entity.isSpectator() && entity.isPickable() && entity != owner && !hitEntities.contains(entity.getUUID()),
                pos.distanceToSqr(endPos)
        );

        if (entityHit != null) {
            hitEntities.add(entityHit.getEntity().getUUID());
            if (entityHitAction.onHit(level, this, entityHit)) {
                return true;
            }
        }

        if (blockHit.getType() != HitResult.Type.MISS) {
            if (blockHitAction.onHit(level, this, blockHit)) {
                return true;
            }
        }

        trailRenderer.render(level, pos, nextPos);

        this.pos = nextPos;
        return false;
    }

    public Entity getOwner() { return owner; }
    public Vec3 getVelocity() { return velocity; }
    public void setVelocity(Vec3 velocity) { this.velocity = velocity; }

}