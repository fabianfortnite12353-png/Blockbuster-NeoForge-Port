package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.entity.LivingEntity;

public class WaterAllergy extends Ability
{
    @Override
    public void update(LivingEntity target)
    {
        if (target.isInWaterRainOrBubble())
        {
            target.hurt(target.damageSources().drown(), 1.0F);
        }
    }
}
