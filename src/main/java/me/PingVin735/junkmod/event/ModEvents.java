package me.PingVin735.junkmod.event;

import me.PingVin735.junkmod.disorder.DisorderManager;
import me.PingVin735.junkmod.network.TestPossessInputPayload;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class ModEvents {

    public static final Map<UUID, Long> abilityCooldowns = new HashMap<>();


    public static void initialize() {

        ServerPlayNetworking.registerGlobalReceiver(TestPossessInputPayload.TYPE, ((payload, context) -> {
            ServerPlayer player = context.player();
            ServerLevel level = player.level();
            context.server().execute(() -> handleTestPossessInput(player, payload, level)
            );
        }));


        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register(((message, sender, boundChatType) -> {
            String content = message.signedContent();
            if (content.equals("&psych pyro")){
                DisorderManager.setDisorger(sender, "pyromania");
                sender.sendSystemMessage(Component.literal("У тебя пиромания"));
                return false;
            } else if (content.equals("&psych mega")){
                DisorderManager.setDisorger(sender, "megalomania");
                sender.sendSystemMessage(Component.literal("У тебя бред величия"));
                return false;
            } else if (content.equals("&nopsych")) {
                DisorderManager.setDisorger(sender, "none");
                sender.sendSystemMessage(Component.literal("Ты больше не психопат ебучий"));
                return false;
            }
            return true;
        }));
    }

    private static void handleTestPossessInput(ServerPlayer player, TestPossessInputPayload input, ServerLevel level) {
        if (!player.isSpectator()) return;

        Entity camera = player.getCamera();
        if (!(camera instanceof Mob mob) || !mob.isAlive()) return;

        mob.setYRot(input.yaw());
        mob.setYHeadRot(input.yaw());
        mob.setYBodyRot(input.yaw());
        mob.setXRot(input.pitch());


        float speed = (float) mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        mob.setSpeed(speed * 0.4F);
        mob.setXxa(input.forward());
        mob.setZza(input.strafe());

        if (input.jumping() && mob.onGround()) mob.jumpFromGround();
        if (mob.isInWater()) mob.setYya(input.jumping() ? 2F : 0F);

        player.absSnapTo(mob.getX(), mob.getY(), mob.getZ(), input.yaw(), input.pitch());

        if (input.attack() && !mob.isSwinging()) {
            mob.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
            LivingEntity target = raycastEntity(mob, 3.5);
            if (target != null && mob.level() instanceof ServerLevel serverLevel) {
                mob.doHurtTarget(serverLevel, target);
            }
        }

        if (input.ability()) {
            switch (mob) {
                case Creeper creeper -> {
                    creeper.ignite();
                    }
                case RangedAttackMob rmob -> {
                    long now = level.getGameTime();
                    LivingEntity target = raycastEntity((Mob) rmob, 24);
                    if (target != null && now >= abilityCooldowns.getOrDefault(player.getUUID(), 0L)){
                        rmob.performRangedAttack(target, 1.0F);
                        abilityCooldowns.put(player.getUUID(), now + 20L);
                    }
                }

                default -> {}
            }
        }

    }

    private static LivingEntity raycastEntity(Mob mob, double range) {
        Vec3 eyePos = mob.getEyePosition();
        Vec3 lookVec = mob.getViewVector(1.0F).scale(range);
        Vec3 endPos = eyePos.add(lookVec);
        AABB box = mob.getBoundingBox().expandTowards(lookVec).inflate(1.0);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                mob, eyePos, endPos, box,
                e -> e instanceof LivingEntity ent && !ent.isSpectator() && ent != mob,
                range * range
        );
        return hit != null ? (LivingEntity) hit.getEntity() : null;
    }

}
