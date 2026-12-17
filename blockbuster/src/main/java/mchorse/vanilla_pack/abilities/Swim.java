package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class Swim extends Ability
{
    @Override
    public void update(LivingEntity target)
    {
        updateMotion(target);
    }

    private void updateMotion(LivingEntity target)
    {
        double speed = 0.35;

        if (target.isInWater())
        {
            if (target.zza != 0 || target.xxa != 0)
            {
                float a = target.getYRot() / 180 * (float) Math.PI;

                float f1 = Mth.sin(a);
                float f2 = Mth.cos(a);

                double x = (double) (target.xxa * f2 - target.zza * f1) * speed;
                double z = (double) (target.zza * f2 + target.xxa * f1) * speed;
                double y = -Mth.sin((float) (target.getXRot() / 180 * Math.PI)) * target.zza * speed;

                target.setDeltaMovement(x, y, z);
                target.hurtMarked = true;
            }
            else
            {
                Vec3 motion = target.getDeltaMovement();
                double y = motion.y * 0.6;

                if (y < 0)
                {
                    y = 0;
                }

                target.setDeltaMovement(motion.x * 0.6, y, motion.z);
                target.hurtMarked = true;
            }
        }
    }
}
