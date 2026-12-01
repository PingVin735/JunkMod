package me.PingVin735.junkmod;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

public class ModAttachment {
    public static final AttachmentType<String> PLAYER_DISORDER = AttachmentRegistry.create(Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "player_disorder"),
            builder -> builder
                    .initializer(() -> "junkmod:none")
                    .persistent(Codec.STRING)
                    .syncWith(ByteBufCodecs.STRING_UTF8, AttachmentSyncPredicate.all())
    );

}
