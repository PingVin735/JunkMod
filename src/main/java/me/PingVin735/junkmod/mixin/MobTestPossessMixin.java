package me.PingVin735.junkmod.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobTestPossessMixin {

    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void cancelAiWhenControlled(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (self.level() instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                if (player.isSpectator() && player.getCamera() == self) {
                    ci.cancel();
                    return;
                }
            }
        }
    }
}
