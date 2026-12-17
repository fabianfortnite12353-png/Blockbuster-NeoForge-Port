package mchorse.metamorph.client.render;

import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;

public interface IEntityMorphBodyPartPass
{
    Object arm(EntityRenderDispatcher dispatcher, LivingEntity dummy, EntityMorph morph);

    /** Undo {@link #arm}; null-tolerant, and safe to call twice. */
    void disarm(Object armed);

    IEntityMorphBodyPartPass NOOP = new IEntityMorphBodyPartPass()
    {
        @Override
        public Object arm(EntityRenderDispatcher dispatcher, LivingEntity dummy, EntityMorph morph)
        {
            return null;
        }

        @Override
        public void disarm(Object armed)
        {}
    };
}
