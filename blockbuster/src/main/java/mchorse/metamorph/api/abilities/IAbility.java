package mchorse.metamorph.api.abilities;

import net.minecraft.world.entity.LivingEntity;

public interface IAbility
{
    public void update(LivingEntity target);

    /**
     * This method should be invoked when the player is about to get morphed.
     */
    public void onMorph(LivingEntity target);

    public void onDemorph(LivingEntity target);
}
