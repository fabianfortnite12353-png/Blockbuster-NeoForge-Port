package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.entity.LivingEntity;

public class Climb extends Ability
{
    @Override
    public void update(LivingEntity target)
    {
        /* Works properly only on client side :( */
        if (target.horizontalCollision)
        {
            target.setDeltaMovement(target.getDeltaMovement().x, target.isShiftKeyDown() ? 0 : 0.2D, target.getDeltaMovement().z);
            target.hurtMarked = true;
        }

        /* Fucking server doesn't handles climbing properly, that's why I
         * have to reset fall distance in order to save player lifes */
        target.fallDistance = 0.0F;
    }
}
