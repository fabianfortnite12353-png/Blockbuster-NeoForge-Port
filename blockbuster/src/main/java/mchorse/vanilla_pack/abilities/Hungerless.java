package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class Hungerless extends Ability
{
    @Override
    public void update(LivingEntity target)
    {
        if (target.hasEffect(MobEffects.HUNGER))
        {
            this.onMorph(target);
        }
    }

    @Override
    public void onMorph(LivingEntity target)
    {
        target.removeEffect(MobEffects.HUNGER);
    }
}
