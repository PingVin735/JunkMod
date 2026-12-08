package me.PingVin735.junkmod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.PingVin735.junkmod.disorder.PlayerDisorderData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public class ModAttachment {

    public static final Codec<PlayerDisorderData> DISORDER_DATA_CODEC = RecordCodecBuilder.create(instance ->
    instance.group(
            //Codec.STRING.fieldOf("disorderId").forGetter(PlayerDisorderData::getCurrentDisorderId),
            Codec.INT.fieldOf("cd1").forGetter(PlayerDisorderData::getCooldownN1),
            Codec.INT.fieldOf("cd2").forGetter(PlayerDisorderData::getCooldownN2),
            Codec.INT.fieldOf("cd3").forGetter(PlayerDisorderData::getCooldownN3),
            Codec.BOOL.fieldOf("isCharging").forGetter(PlayerDisorderData::isCharging),
            Codec.INT.fieldOf("chargeLevel").forGetter(PlayerDisorderData::getChargeLevel),
            Codec.INT.fieldOf("maxCharge").forGetter(PlayerDisorderData::getMaxCharge),
            Codec.INT.fieldOf("chargingButton").forGetter(PlayerDisorderData::getChargingButton)
        ).apply(instance, PlayerDisorderData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerDisorderData> DISORDER_DATA_STREAM_CODEC = StreamCodec.composite(
            //ByteBufCodecs.STRING_UTF8, PlayerDisorderData::getCurrentDisorderId,
            ByteBufCodecs.INT, PlayerDisorderData::getCooldownN1,
            ByteBufCodecs.INT, PlayerDisorderData::getCooldownN2,
            ByteBufCodecs.INT, PlayerDisorderData::getCooldownN3,
            ByteBufCodecs.BOOL, PlayerDisorderData::isCharging,
            ByteBufCodecs.INT, PlayerDisorderData::getChargeLevel,
            ByteBufCodecs.INT, PlayerDisorderData::getMaxCharge,
            ByteBufCodecs.INT, PlayerDisorderData::getChargingButton,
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
            Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "player_disorder"),
            builder -> builder
                    .initializer(PlayerDisorderData::new)
                    .persistent(DISORDER_DATA_CODEC)
                    .syncWith(DISORDER_DATA_STREAM_CODEC, AttachmentSyncPredicate.all()));
}
