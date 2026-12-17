package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public abstract class PotionAbility extends Ability
{
    protected Holder<MobEffect> potion;
    protected int duration = 1200;

    @Override
    public void update(LivingEntity target)
    {
        MobEffectInstance effect = target.getEffect(this.potion);

        if (effect == null || effect.getDuration() < 300)
        {
            this.onDemorph(target);
            this.onMorph(target);
        }
    }

    @Override
    public void onMorph(LivingEntity target)
    {
        target.addEffect(new MobEffectInstance(this.potion, this.duration, 0, false, false));
    }

    @Override
    public void onDemorph(LivingEntity target)
    {
        target.removeEffect(this.potion);
    }
}
