package me.PingVin735.junkmod.ai;

import me.PingVin735.junkmod.system.OwnerSystem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.UUID;

public class FollowOwnerGoal extends Goal {

    private Mob mob;
    private LivingEntity owner;
    private int pathRecalcTimer;

    public FollowOwnerGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity currentOwner = OwnerSystem.getOwner(this.mob);
        if (currentOwner == null || currentOwner.isSpectator() || mob.getTarget() != null) {
            return false;
        }
        if (this.mob.distanceToSqr(currentOwner) < 16.0){
            return false;
        }
        this.owner = currentOwner;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone()
                && this.mob.getTarget() == null
                && this.mob.distanceToSqr(owner) > 4.0;
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookAt(this.owner, 10.0F, (float) this.mob.getMaxHeadXRot());

        if (--this.pathRecalcTimer <= 0){
            this.pathRecalcTimer = 10;

            if (this.mob.isLeashed() || this.mob.getVehicle() != null) return;

            this.mob.getNavigation().moveTo(this.owner, 1.2);
        }
    }

}
