package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.entity.LivingEntity;

public class PreventFall extends Ability
{
    @Override
    public void update(LivingEntity player)
    {
        player.fallDistance = 0.0F;
    }
}
