package me.PingVin735.junkmod.system;

import me.PingVin735.junkmod.ModAttachment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;


import java.util.UUID;

public class OwnerSystem {

    public static void setOwner (Mob mob, LivingEntity owner) {
        if (owner == null){
            mob.removeAttached(ModAttachment.MOB_OWNER);
        } else {
            mob.setAttached(ModAttachment.MOB_OWNER, owner.getUUID());
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
    }

    public static LivingEntity getOwner(Mob mob) {
        UUID uuid = mob.getAttached(ModAttachment.MOB_OWNER);
        if (uuid != null && mob.level() instanceof ServerLevel level) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof LivingEntity owner) {
                return owner;
            }
        }
        return null;
    }


    public  static  boolean hasOwner(Mob mob) {
        return mob.hasAttached(ModAttachment.MOB_OWNER);
    }
}
