package me.PingVin735.junkmod;

import me.PingVin735.junkmod.block.ModBlocks;
import me.PingVin735.junkmod.creativemodetabs.ModCreativeModeTabs;
import me.PingVin735.junkmod.disorder.DisorderManager;
import me.PingVin735.junkmod.disorder.DisorderRegistry;
import me.PingVin735.junkmod.event.ModEvents;
import me.PingVin735.junkmod.item.ModItems;
import me.PingVin735.junkmod.network.PacketRegistration;
import me.PingVin735.junkmod.system.VirtualProjectileSystem.ProjectileManager;
import me.PingVin735.junkmod.system.VirtualProjectileSystem.VirtualProjectile;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class JunkMod implements ModInitializer {

    public static final String MOD_ID = "junkmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModCreativeModeTabs.initialize();
        ModItems.initialize();
        ModBlocks.initialize();
        ModAttachment.initialize();
        ProjectileManager.initialize();

        PacketRegistration.initialize();
        ModEvents.initialize();


        // test Disorder

        DisorderRegistry.initialize();
        DisorderManager.initialize();

    }
}
