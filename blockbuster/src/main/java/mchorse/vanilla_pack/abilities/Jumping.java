package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class Jumping extends Ability
{
    @Override
    public void update(LivingEntity target)
    {
        boolean moving = target.xxa != 0 || target.zza != 0;

        if (target.onGround() && moving && !target.isInWater())
        {
            Vec3 motion = target.getDeltaMovement();

            target.setDeltaMovement(motion.x, motion.y + 0.5D, motion.z);
            target.hurtMarked = true;
        }
    }
}
