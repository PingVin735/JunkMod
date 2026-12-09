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

public class ModAttachment {

    public static final Codec<PlayerDisorderData> DISORDER_DATA_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.fieldOf("isCharging").forGetter(PlayerDisorderData::isCharging),
                    Codec.INT.fieldOf("chargeLevel").forGetter(PlayerDisorderData::getChargeLevel),
                    Codec.INT.fieldOf("maxCharge").forGetter(PlayerDisorderData::getMaxCharge),
                    Codec.INT.fieldOf("chargingButton").forGetter(PlayerDisorderData::getChargingButton),
                    Codec.BOOL.fieldOf("isSustaining").forGetter(PlayerDisorderData::isSustaining),
                    Codec.INT.fieldOf("sustainLevel").forGetter(PlayerDisorderData::getSustainLevel),
                    Codec.INT.fieldOf("sustainingButton").forGetter(PlayerDisorderData::getSustainingButton)
            ).apply(instance, PlayerDisorderData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerDisorderData> DISORDER_DATA_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PlayerDisorderData::isCharging,
            ByteBufCodecs.INT, PlayerDisorderData::getChargeLevel,
            ByteBufCodecs.INT, PlayerDisorderData::getMaxCharge,
            ByteBufCodecs.INT, PlayerDisorderData::getChargingButton,
            ByteBufCodecs.BOOL, PlayerDisorderData::isSustaining,
            ByteBufCodecs.INT, PlayerDisorderData::getSustainLevel,
            ByteBufCodecs.INT, PlayerDisorderData::getSustainingButton,
            PlayerDisorderData::new
    );

    public static final AttachmentType<String> PLAYER_DISORDER_ID = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "disorder_id"),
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
}
