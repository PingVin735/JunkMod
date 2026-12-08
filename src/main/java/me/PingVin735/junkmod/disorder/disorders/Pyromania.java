package me.PingVin735.junkmod.disorder.disorders;

import me.PingVin735.junkmod.disorder.IDisorder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Pyromania implements IDisorder {

    @Override
    public String getId() {
        return "pyromania";
    }

    @Override
    public void onTick(Player player) {
        fireRegen(player, 10);
    }

    @Override
    public void onActionN1(Player player) {
        player.sendSystemMessage(Component.literal("Начало!"));
        HitResult hit = player.pick(5, 1.0F, false);
        if (hit.getType() == HitResult.Type.BLOCK) {
            player.sendSystemMessage(Component.literal("Блок!"));
            BlockState state = player.level().getBlockState(new BlockPos((int) hit.getLocation().x, (int) hit.getLocation().y, (int) hit.getLocation().z));
            if (state.getBlock() == Blocks.FIRE){
                player.sendSystemMessage(Component.literal("ОГОНЬ!"));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1, 0, true, false));
            }
        }
        else {
            player.sendSystemMessage(Component.literal("Не блок!"));
        }
        player.sendSystemMessage(Component.literal("Конец!"));
    }

    // Func for abilities
    private void fireRegen(Player player, int range) {
        Vec3 pos = player.getClientPosition();
        int x = (int) pos.x;
        int y = (int) pos.y;
        int z = (int) pos.z;

        int fireCount = 0;

        for (int i = -range; i <= range; i++){
            for (int j = -range; j <= range; j++){
                for (int k = -range; k <= range; k++){

                    BlockState state = player.level().getBlockState(new BlockPos(x + i, y + j, z + k));
                    if (state.getBlock() == Blocks.FIRE) {
                        fireCount++;
                    }
                }
            }
        }
        int amplifier = -1;
        if (fireCount >= 5) amplifier++;
        if (fireCount >= 20) amplifier++;
        if (fireCount >= 35) amplifier++;

        if (amplifier != -1 ) player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1, amplifier, true, false));
    }
}
