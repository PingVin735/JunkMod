package me.PingVin735.junkmod.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;


public class VoidItem extends Item{

    public VoidItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();

        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        //level.levelEvent(2001, pos, Block.getId(state));
        if (level instanceof ServerLevel serverLevel){
            serverLevel.sendParticles(
                    ParticleTypes.PORTAL,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    15,
                    0.0, 0.0, 0.0,
                    0.5
            );
        }
        level.playLocalSound(pos, SoundEvents.CONDUIT_DEACTIVATE, SoundSource.BLOCKS, 1, 1, true);
        level.removeBlock(pos, false);



        return InteractionResult.SUCCESS;
    }
}
