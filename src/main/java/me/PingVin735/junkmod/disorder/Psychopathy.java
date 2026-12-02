package me.PingVin735.junkmod.disorder;


import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

public class Psychopathy implements IDisorder {
    @Override
    public String getId() {return "psychopathy";}

    @Override
    public void onInteractionN1(Player player) {
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 0, false, false));
    }
}
