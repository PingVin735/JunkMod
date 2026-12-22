package me.PingVin735.junkmod.mixin;


import me.PingVin735.junkmod.ModAttachment;
import me.PingVin735.junkmod.ai.AttackOwnerTargetGoal;
import me.PingVin735.junkmod.ai.FollowOwnerGoal;
import me.PingVin735.junkmod.system.OwnerSystem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(Mob.class)
public abstract class MobMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void addOwnerGoals(EntityType<? extends Mob> type, Level level, CallbackInfo ci) {

        Mob self = (Mob) (Object) this;

        if (self instanceof PathfinderMob pathfinderMob) {
            self.getGoalSelector().addGoal(1, new FollowOwnerGoal(pathfinderMob));
            self.getGoalSelector().addGoal(6, new AttackOwnerTargetGoal(pathfinderMob));
        }
    }

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void preventAttackingOwner(@Nullable LivingEntity target, CallbackInfo ci) {
        Mob self = (Mob) (Object) this;

        if (target != null && OwnerSystem.hasOwner(self)) {
            LivingEntity owner = OwnerSystem.getOwner(self);

            if (target == owner){
                ci.cancel();
                return;
            }

            if (target instanceof Mob otherMob) {
                LivingEntity otherOwner = OwnerSystem.getOwner(otherMob);
                if (owner == otherOwner) {
                    ci.cancel();
                }
            }
        }
    }
}
