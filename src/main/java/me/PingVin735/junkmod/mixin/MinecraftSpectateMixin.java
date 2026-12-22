package me.PingVin735.junkmod.mixin;


import net.minecraft.network.protocol.game.ServerboundSpectatorActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MinecraftSpectateMixin {

    @Shadow public ServerPlayer player;

    @Inject(method = "handleSpectatorAction", at = @At("HEAD"), cancellable = true)
    private void ignoreSpectSwap(ServerboundSpectatorActionPacket packet, CallbackInfo ci) {
        if (this.player.isSpectator() && this.player.getCamera() instanceof Mob) {
            ci.cancel();
        }
    }
}
