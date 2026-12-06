package me.PingVin735.junkmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import me.PingVin735.junkmod.JunkMod;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class ModKeybinds {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "disorders");
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ID);

    public static final KeyMapping DISORDER_ACTION_N1 = new KeyMapping(
            "key.junkmod.disorder_interaction_n1",
            InputConstants.KEY_R,
            CATEGORY
    );

    public static final KeyMapping DISORDER_ACTION_N2 = new KeyMapping(
            "key.junkmod.disorder_interaction_n2",
            InputConstants.KEY_G,
            CATEGORY
    );

    public static final KeyMapping DISORDER_ACTION_N3 = new KeyMapping(
            "key.junkmod.disorder_interaction_n3",
            InputConstants.KEY_B,
            CATEGORY
    );

    public static void initialize(){
        KeyMappingHelper.registerKeyMapping(DISORDER_ACTION_N1);
        KeyMappingHelper.registerKeyMapping(DISORDER_ACTION_N2);
        KeyMappingHelper.registerKeyMapping(DISORDER_ACTION_N3);
    }

}