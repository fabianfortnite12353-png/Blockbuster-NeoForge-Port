package mchorse.metamorph.api.abilities;

import net.minecraft.world.entity.LivingEntity;

public abstract class Ability implements IAbility
{
    @Override
    public void onMorph(LivingEntity player)
    {}

    @Override
    public void onDemorph(LivingEntity player)
    {}
}
