package mchorse.vanilla_pack.attacks;

import mchorse.metamorph.api.MorphHandler;
import mchorse.metamorph.api.abilities.IAttackAbility;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class KnockbackAttack implements IAttackAbility
{
    @Override
    public void attack(final Entity target, LivingEntity source)
    {
        final Vec3 look = source.getViewVector(1.0F);
        final double d = 1;

        Runnable task = new Runnable()
        {
            @Override
            public void run()
            {
                target.setDeltaMovement(look.x * d, 1, look.z * d);
                target.hurtMarked = true;
            }
        };

        if (!source.level().isClientSide)
        {
            MorphHandler.FUTURE_TASKS_SERVER.add(task);
        }
        else
        {
            MorphHandler.FUTURE_TASKS_CLIENT.add(task);
        }
    }
}
