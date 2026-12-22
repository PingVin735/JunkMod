package me.PingVin735.junkmod.ai;

import me.PingVin735.junkmod.ModAttachment;
import me.PingVin735.junkmod.system.OwnerSystem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import java.util.EnumSet;
import java.util.UUID;

public class AttackOwnerTargetGoal extends TargetGoal {

    private Mob mob;;
    private LivingEntity targetToAttack;
    private int lastOwnerAttackTime;


    public AttackOwnerTargetGoal(Mob mob) {
        super(mob, false);
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }


    @Override
    public boolean canUse() {
        LivingEntity owner = OwnerSystem.getOwner(this.mob);
        if (owner == null) return false;

        this.targetToAttack = owner.getLastHurtMob();
        int attackTime = owner.getLastHurtByMobTimestamp();

        if (attackTime == this.lastOwnerAttackTime || this.targetToAttack == null) {
            return false;
        }

        if (this.targetToAttack == owner || hasSameOwner(this.targetToAttack)) {
            return false;
        }

        return this.canAttack(this.targetToAttack, TargetingConditions.DEFAULT);
    }


    @Override
    public void start() {
        this.mob.setTarget(this.targetToAttack);

        LivingEntity owner = OwnerSystem.getOwner(this.mob);
        if (owner != null) {
            this.lastOwnerAttackTime = owner.getLastHurtMobTimestamp();
        }
        super.start();
    }

    private boolean hasSameOwner(LivingEntity target) {
        if (target instanceof Mob otherMob) {
            UUID myOwner = this.mob.getAttached(ModAttachment.MOB_OWNER);
            UUID otherOwner = otherMob.getAttached(ModAttachment.MOB_OWNER);
            return myOwner != null && myOwner.equals(otherOwner);
        }
        return false;
    }

}
