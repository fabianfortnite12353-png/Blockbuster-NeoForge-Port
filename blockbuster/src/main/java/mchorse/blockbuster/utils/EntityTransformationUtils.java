package mchorse.blockbuster.utils;

import net.minecraft.world.entity.Entity;

public class EntityTransformationUtils
{
    public static double getPrevPrevPosX(Entity entity)
    {
        if (entity instanceof IEntityPrevPrevPos history)
        {
            return history.blockbuster$getPrevPrevPosX();
        }

        return 0;
    }

    public static double getPrevPrevPosY(Entity entity)
    {
        if (entity instanceof IEntityPrevPrevPos history)
        {
            return history.blockbuster$getPrevPrevPosY();
        }

        return 0;
    }

    public static double getPrevPrevPosZ(Entity entity)
    {
        if (entity instanceof IEntityPrevPrevPos history)
        {
            return history.blockbuster$getPrevPrevPosZ();
        }

        return 0;
    }
}
