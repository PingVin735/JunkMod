package me.PingVin735.junkmod.client;

import net.fabricmc.api.ClientModInitializer;

public class JunkModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModKeybinds.initialize();
        ModClientEvents.initialize();
    }
}
