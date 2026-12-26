package me.PingVin735.junkmod.creativemodetabs;

import me.PingVin735.junkmod.JunkMod;
import me.PingVin735.junkmod.block.ModBlocks;
import me.PingVin735.junkmod.item.ModItems;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;


public class ModCreativeModeTabs {

    public static final CreativeModeTab JUNK_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "junk"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.FUN_BLOCK))
                    .title(Component.translatable("creativemodetab.junkmod.junk"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.TEST_ITEM);
                        output.accept(ModBlocks.FUN_BLOCK);
                        output.accept(ModItems.LEUCOTOME);
                        output.accept(ModItems.VOID);
                        output.accept(ModItems.BOX_OF_EVERYTHING);
                        output.accept(ModItems.UNLIMITED_COUPON);
                    })
                    .build());

    public static void initialize(){
        JunkMod.LOGGER.info("Initialize Creative Tabs for " + JunkMod.MOD_ID);
    }
}
