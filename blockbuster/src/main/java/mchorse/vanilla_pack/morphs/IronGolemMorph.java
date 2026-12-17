package mchorse.vanilla_pack.morphs;

import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class IronGolemMorph extends EntityMorph
{
    @Override
    public void update(LivingEntity target)
    {
        target.setDeltaMovement(dampVelocity(target.getDeltaMovement()));

        super.update(target);
    }

    public static Vec3 dampVelocity(Vec3 v)
    {
        double mx = v.x;
        double my = v.y;
        double mz = v.z;

        if (my > 0)
        {
            my *= 0.9;
        }
        else
        {
            mx *= 0.5;
            mz *= 0.5;
            my *= 1.3;
        }

        mx *= 0.5;
        mz *= 0.5;

        return new Vec3(mx, my, mz);
    }

    @Override
    public AbstractMorph create()
    {
        return new IronGolemMorph();
    }
}
