package me.PingVin735.junkmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ItemEntity.class)
public abstract class SaplingsSetMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void tryPlantSapling(CallbackInfo ci) {
        ItemEntity itemEntity = (ItemEntity) (Object) this;

        if (itemEntity.level().isClientSide()) return;

        if (!itemEntity.onGround()
                || itemEntity.getAge() < 100
                || itemEntity.getAge() % 20 != 0) return;

        ItemStack itemStack = itemEntity.getItem();

        if (!itemStack.is(ItemTags.SAPLINGS)) return;

        if (itemStack.getItem() instanceof BlockItem blockItem) {

            BlockPos centerPos = itemEntity.blockPosition();
            BlockState blockState = blockItem.getBlock().defaultBlockState();

            List<BlockPos> validPositions = new ArrayList<>();
            for (int x = -2; x < 2; x++){
                for (int y = -1; y < 1; y++) {
                    for (int z = -2; z < 2; z++) {
                        BlockPos currentPos = centerPos.offset(x, y, z);
                        if (itemEntity.level().getBlockState(currentPos).isAir()
                                && blockState.canSurvive(itemEntity.level(), currentPos)) {
                            validPositions.add(currentPos);
                        }
                    }
                }
            }

            if (validPositions.isEmpty()) return;

            BlockPos selectedPos = validPositions.get(itemEntity.level().getRandom().nextInt(validPositions.size()));

            itemEntity.level().setBlockAndUpdate(selectedPos, blockState);
            itemEntity.level().playSound(
                    null,
                    selectedPos.getX(),
                    selectedPos.getY(),
                    selectedPos.getZ(),
                    SoundEvents.GRASS_PLACE,
                    SoundSource.BLOCKS,
                    1,
                    1);
            itemStack.shrink(1);
            if (itemStack.isEmpty()) itemEntity.discard();
        }

    }
}
