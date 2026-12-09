package me.PingVin735.junkmod.disorder.disorders;

import me.PingVin735.junkmod.disorder.IDisorder;
import me.PingVin735.junkmod.disorder.PlayerDisorderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;


public class Pyromania implements IDisorder {

    @Override
    public String getId() {
        return "pyromania";
    }




    @Override
    public boolean canUse(Player player, PlayerDisorderState state, int button) {
            return state.getInt(cdKey(button), 0) <= 0;

    }

    @Override
    public void payCost(Player player, PlayerDisorderState state, int button, int heldingTicks) {
        state.setInt(cdKey(button), switch (button) {
            case 1 -> getN1Cooldown();
            case 2 -> getN2Cooldown();
            case 3 -> getN3Cooldown();
            default -> 0;
        });
    }

    @Override
    public void tickState(Player player, PlayerDisorderState state) {
        tickCooldowns(state);
    }

    @Override
    public void onTick(Player player) {
        if (player.tickCount % 20 == 0) fireRegen(player, 10);
    }

    @Override
    public void onChargedActionN1(Player player, int chargeLevel) {
        fireBurst(player, chargeLevel);
    }
    @Override public ActionType getN1ActionType() { return ActionType.CHARGED; }
    @Override public int getN1MaxCharge() { return 100; }
    @Override public int getN1Cooldown() { return 100; }
    @Override
    public void onChargingN1(Player player, int chargeLevel) {
        if (!(player.level() instanceof ServerLevel level)){ return;}

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        double height = player.getBbHeight();
        double width = player.getBbWidth();

        y = y + (height * 0.45);


        int count =  chargeLevel * 10 / getN1MaxCharge() + 1;
        double speed = ((double) chargeLevel) / getN1MaxCharge();
        level.sendParticles(ParticleTypes.FLAME, true, true, x, y, z, count, 0, 0, 0, speed);
        level.sendParticles(ParticleTypes.SMOKE, true, true, x, y, z, count, width/2, height/2, width/2, 0.05);
    }

    // Func for abilities
    private void fireRegen(Player player, int range) {
        BlockPos pos = player.blockPosition();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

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

        if (amplifier != -1 ) player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, amplifier, true, false));
    }

    private void fireBurst(Player player, int chargeLevel){
        if (!(player.level() instanceof ServerLevel level)){ return;}
        BlockPos pos = player.blockPosition();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        level.sendParticles(ParticleTypes.FLAME, true, true, x, y, z, 150, 0, 0, 0, 2);
        level.playSound(null, new BlockPos(x, y, z), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 2, 1);

        int range = 10 * chargeLevel / getN1MaxCharge();
        double maxChance = 0.25;
        double chance =  maxChance * chargeLevel / getN1MaxCharge();

        for (int i = -range; i <= range; i++){
            for (int j = -range; j <= range; j++){
                for (int k = -range; k <= range; k++){
                    BlockPos blockPos = new BlockPos(x + i, y + j, z + k);
                    BlockState state = level.getBlockState(blockPos);
                    if (state.isAir() && level.getRandom().nextDouble() <= chance) {
                        level.sendParticles(ParticleTypes.FLAME, true, true, x+i, y+j, z+k, 10, 0.5, 0.5, 0.5, 0.05);
                        level.playSound(null, new BlockPos(x, y, z), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, (float) 0.5, 1);
                        level.setBlockAndUpdate(blockPos, Blocks.FIRE.defaultBlockState());
                    }
                }
            }
        }
    }
}
