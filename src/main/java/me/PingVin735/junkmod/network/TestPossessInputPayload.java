package me.PingVin735.junkmod.network;

import me.PingVin735.junkmod.JunkMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TestPossessInputPayload(
        float forward,
        float strafe,
        boolean jumping,
        float yaw,
        float pitch,
        boolean attack,
        boolean ability
) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(JunkMod.MOD_ID, "test_possess_input");
    public static final Type<TestPossessInputPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, TestPossessInputPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, TestPossessInputPayload::forward,
            ByteBufCodecs.FLOAT, TestPossessInputPayload::strafe,
            ByteBufCodecs.BOOL, TestPossessInputPayload::jumping,
            ByteBufCodecs.FLOAT, TestPossessInputPayload::yaw,
            ByteBufCodecs.FLOAT, TestPossessInputPayload::pitch,
            ByteBufCodecs.BOOL, TestPossessInputPayload::attack,
            ByteBufCodecs.BOOL, TestPossessInputPayload::ability,
            TestPossessInputPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}