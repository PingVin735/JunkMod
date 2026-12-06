package me.PingVin735.junkmod.client;

import me.PingVin735.junkmod.client.datagen.ModBlockLootTableProvider;
import me.PingVin735.junkmod.client.datagen.ModBlockTagProvider;
import me.PingVin735.junkmod.client.datagen.ModModelProvider;
import me.PingVin735.junkmod.client.datagen.ModRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class JunkModDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(ModModelProvider::new);
        pack.addProvider(ModBlockTagProvider::new);
        pack.addProvider(ModBlockLootTableProvider::new);
        pack.addProvider(ModRecipeProvider::new);
    }
}
