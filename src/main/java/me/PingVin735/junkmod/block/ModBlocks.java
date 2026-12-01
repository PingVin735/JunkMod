package me.PingVin735.junkmod.block;

import me.PingVin735.junkmod.JunkMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class ModBlocks {

    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> function){
        Identifier id = Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, name);
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
        Block toRegister = function.apply(BlockBehaviour.Properties.of().setId(key));
        registerBlockItem(name, toRegister);
        return Registry.register(BuiltInRegistries.BLOCK, id, toRegister);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, name),
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix()
                        .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, name)))));
    }

    public static ResourceKey<Block> getRK(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).get();
    }


    //Blocks

    public static final Block FUN_BLOCK = registerBlock("fun_block", properties ->
            new FunBlock(properties
                    .strength(0.5f)
                    .friction(20f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    //


    public static void initialize() {
        JunkMod.LOGGER.info("Initialize Blocks for " + JunkMod.MOD_ID);
    }
}
