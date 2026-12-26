package me.PingVin735.junkmod.item.custom;

import me.PingVin735.junkmod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class BoxOfEverythingItem extends Item {

    private enum BoxEvent {
        ITEM(20 * 30),
        BLOCK(20 * 30),
        MOB(20 * 60),
        LOOT_BARREL(20 * 300);
        //BIOME(20 * 420),
        //STRUCTURE(20 * 600);

        private final int cooldownTicks;


        BoxEvent(int cooldownTicks) {
            this.cooldownTicks = cooldownTicks;
        }

        public int getCooldownTicks(){
            return cooldownTicks;
        }
    }



    public BoxOfEverythingItem(Properties properties) {
        super(properties);
    }


    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity user) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player)) return false;

        int usedTicks = this.getUseDuration(itemStack, player) - remainingTime;

        if (usedTicks >= 5) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel){
                BlockPos targetPos = getTargetPos(serverLevel, player, 15.0);

                BoxEvent[] events = BoxEvent.values();
                BoxEvent selectedEvent = events[serverLevel.getRandom().nextInt(events.length)];

                executeEvent(selectedEvent, serverLevel, targetPos);

                if (player.getInventory().contains(new ItemStack(ModItems.UNLIMITED_COUPON))) {
                    player.getCooldowns().addCooldown(itemStack, 20);
                }
                else player.getCooldowns().addCooldown(itemStack, selectedEvent.getCooldownTicks());

            }
            return true;
        }
        return false;
    }

    private BlockPos getTargetPos(ServerLevel level, Player player, double maxDistance){
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() == HitResult.Type.BLOCK && hit.getLocation(). distanceTo(player.position()) <= maxDistance){
            return hit.getBlockPos().above();
        }
        return player.blockPosition();
    }

    private void executeEvent(BoxEvent event, ServerLevel level, BlockPos pos){
        switch (event) {
            case ITEM -> spawnRandomItem(level, Vec3.atCenterOf(pos));
            case BLOCK -> spawnRandomBlock(level, pos);
            case MOB -> spawnRandomMob(level, pos);
            case LOOT_BARREL -> spawnRandomLootBarrel(level, pos);
        }
    }

    private void spawnRandomItem(ServerLevel level, Vec3 pos){
        BuiltInRegistries.ITEM.getRandom(level.getRandom()).ifPresent(holder -> {
            Item item = holder.value();
            if (item != Items.AIR) {
                level.addFreshEntity(new ItemEntity(level, pos.x, pos.y, pos.z, new ItemStack(item)));
                level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_LEVELUP, SoundSource.AMBIENT, 1, 1);
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, true, true, pos.x, pos.y, pos.z, 50, 0, 0, 0, 0.2);
            }
        });
    }

    private void spawnRandomBlock(ServerLevel level, BlockPos pos){
        BuiltInRegistries.BLOCK.getRandom(level.getRandom()).ifPresent(holder -> {
            Block block = holder.value();
            if (block != Blocks.AIR) {
                level.setBlockAndUpdate(pos, block.defaultBlockState());
                level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,  SoundEvents.PLAYER_LEVELUP, SoundSource.AMBIENT, 1, 1);
                level.sendParticles(ParticleTypes.END_ROD, true, true, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 75, 0, 0, 0, 0.35);
            }
        });
    }

    private void spawnRandomMob(ServerLevel level, BlockPos pos){
        List<EntityType<?>> mobs = BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> type.getCategory() != MobCategory.MISC)
                .toList();
        if (!mobs.isEmpty()){
            EntityType<?> mob = mobs.get(level.getRandom().nextInt(mobs.size()));
            mob.spawn(level, pos, EntitySpawnReason.EVENT);
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,  SoundEvents.PLAYER_LEVELUP, SoundSource.AMBIENT, 1, 1);
            level.sendParticles(ParticleTypes.END_ROD, true, true, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 75, 0, 0, 0, 0.35);
        }
    }

    private void spawnRandomLootBarrel(ServerLevel level, BlockPos pos) {
        var lootLookup = level.getServer()
                .reloadableRegistries()
                .lookup()
                .lookupOrThrow(Registries.LOOT_TABLE);

        List<ResourceKey<LootTable>> lootKeys = lootLookup.listElementIds()
                .filter(key -> {
                    String path = key.identifier().getPath();
                    return !path.startsWith("blocks/") && !path.startsWith("entities/");
                }) 
                .toList();

        if (!lootKeys.isEmpty()) {
            ResourceKey<LootTable> randomLootKey = lootKeys.get(level.getRandom().nextInt(lootKeys.size()));

            level.setBlock(pos, Blocks.BARREL.defaultBlockState(), Block.UPDATE_ALL);
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,  SoundEvents.PLAYER_LEVELUP, SoundSource.AMBIENT, 1, 1);
            level.sendParticles(ParticleTypes.END_ROD, true, true, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 75, 0, 0, 0, 0.35);

            if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
                barrel.setLootTable(randomLootKey, level.getRandom().nextLong());
            }
        }
    }

}
