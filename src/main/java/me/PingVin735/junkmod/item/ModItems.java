package me.PingVin735.junkmod.item;

import me.PingVin735.junkmod.JunkMod;
import me.PingVin735.junkmod.item.custom.BoxOfEverythingItem;
import me.PingVin735.junkmod.item.custom.LeucotomeItem;
import me.PingVin735.junkmod.item.custom.VoidItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {
    private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
        ResourceKey<Item> itemKey = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, name)
        );
        Item item = factory.apply(settings.setId(itemKey));

        return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
    }

    public static ResourceKey<Item> getRK(Item item) {
        return BuiltInRegistries.ITEM.getResourceKey(item).get();
    }


    //Items

    public static final Item TEST_ITEM = registerItem("test_item", Item::new, new Item.Properties());
    public static final Item LEUCOTOME = registerItem("leucotome", LeucotomeItem::new, new Item.Properties().stacksTo(1));
    public static final Item VOID = registerItem("void", VoidItem::new, new Item.Properties().stacksTo(1));
    public static final Item BOX_OF_EVERYTHING = registerItem("box_of_everything", BoxOfEverythingItem::new, new Item.Properties().stacksTo(1));
    public static final Item UNLIMITED_COUPON = registerItem("unlimited_coupon", Item::new, new Item.Properties().stacksTo(1));
    //


    public static void initialize() {
        JunkMod.LOGGER.info("Initialize Items for " + JunkMod.MOD_ID);
    }
}
