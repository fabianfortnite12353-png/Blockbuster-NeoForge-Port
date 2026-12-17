package mchorse.metamorph.capabilities.render;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class MorphDimensionHandler
{
    private MorphDimensionHandler()
    {}

    public static void install()
    {
        AbstractMorph.sizeHandler = new AbstractMorph.ISizeHandler()
        {
            @Override
            public void apply(LivingEntity target, float width, float height, float eyeHeight, boolean applyEye)
            {
                MorphDimensionHandler.apply(target, width, height, eyeHeight, applyEye);
            }

            @Override
            public void clear(LivingEntity target)
            {
                MorphDimensionHandler.clear(target);
            }
        };
    }

    private static void apply(LivingEntity target, float width, float height, float eyeHeight, boolean applyEye)
    {
        if (target instanceof Player && target instanceof IMorphDimensionProvider)
        {
            IMorphDimensionProvider provider = (IMorphDimensionProvider) target;

            provider.metamorph$applyMorphSize(width, height, eyeHeight, applyEye);
            target.refreshDimensions();
        }
    }

    private static void clear(LivingEntity target)
    {
        if (target instanceof Player && target instanceof IMorphDimensionProvider)
        {
            ((IMorphDimensionProvider) target).metamorph$clearMorphSize();
            target.refreshDimensions();
        }
    }
}
