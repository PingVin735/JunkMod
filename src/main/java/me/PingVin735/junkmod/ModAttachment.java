package me.PingVin735.junkmod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import me.PingVin735.junkmod.disorder.PlayerDisorderData;
import me.PingVin735.junkmod.disorder.PlayerDisorderState;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public class ModAttachment {
    //// for disorders
    public static final Codec<PlayerDisorderData> DISORDER_DATA_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.fieldOf("isHolding").forGetter(PlayerDisorderData::isHolding),
                    Codec.INT.fieldOf("holdLevel").forGetter(PlayerDisorderData::getHoldLevel),
                    Codec.INT.fieldOf("maxHold").forGetter(PlayerDisorderData::getMaxHold),
                    Codec.INT.fieldOf("holdingButton").forGetter(PlayerDisorderData::getHoldingButton)
            ).apply(instance, PlayerDisorderData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerDisorderData> DISORDER_DATA_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PlayerDisorderData::isHolding,
            ByteBufCodecs.INT, PlayerDisorderData::getHoldLevel,
            ByteBufCodecs.INT, PlayerDisorderData::getMaxHold,
            ByteBufCodecs.INT, PlayerDisorderData::getHoldingButton,
            PlayerDisorderData::new
    );

    public static final AttachmentType<String> PLAYER_DISORDER_ID = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "player_disorder_id"),
            builder -> builder
                    .initializer(() -> "none")
                    .persistent(Codec.STRING)
                    .syncWith(ByteBufCodecs.STRING_UTF8, AttachmentSyncPredicate.all())
    );

    public static final AttachmentType<PlayerDisorderData> PLAYER_DISORDER_DATA = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "player_disorder_data"),
            builder -> builder
                    .initializer(PlayerDisorderData::new)
                    .persistent(DISORDER_DATA_CODEC)
                    .syncWith(DISORDER_DATA_STREAM_CODEC, AttachmentSyncPredicate.all()));

    public static final AttachmentType<CompoundTag> PLAYER_DISORDER_STATE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "player_disorder_state"),
            builder -> builder
                    .initializer(CompoundTag::new)
                    .persistent(CompoundTag.CODEC)
                    .syncWith(ByteBufCodecs.COMPOUND_TAG, AttachmentSyncPredicate.all()));


    // other

    public static final AttachmentType<UUID> MOB_OWNER = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "mob_owner"),
            builder -> builder
                    .persistent(Codec.STRING.xmap(UUID::fromString, UUID::toString))
                    .syncWith(ByteBufCodecs.STRING_UTF8.map(UUID::fromString, UUID::toString), AttachmentSyncPredicate.all()));


    public static void initialize() {}
}
