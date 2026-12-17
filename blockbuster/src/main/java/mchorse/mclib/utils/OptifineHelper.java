package mchorse.mclib.utils;

import mchorse.blockbuster.client.compat.iris.IrisCompat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

public class OptifineHelper
{
    private OptifineHelper()
    {}

    public static boolean isOptifineShadowPass()
    {
        return IrisCompat.isShadowPass();
    }

    public static void nextEntity(Entity entity)
    {}

    public static void nextBlockEntity(BlockEntity blockEntity)
    {}
}
