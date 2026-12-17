package mchorse.blockbuster.client.render;

import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.formats.obj.ShapeKey;
import mchorse.blockbuster.common.OrientedBB;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import java.util.Map;

public interface IModelCustomMorph
{
    /** Model repository key ({@code ModelCustom.MODELS} lookup). */
    String getKey();

    ModelPose getPose(LivingEntity entity, float partialTicks);

    /** Per-render material overrides (OBJ path); may be {@code null}. */
    Map<String, ResourceLocation> getMaterials();

    /** Shape-key weights for this frame; may be {@code null}. */
    List<ShapeKey> getShapesForRendering(float partialTicks);

    /** Morph-level uniform scale multiplier (multiplies model scale). */
    float getScale();

    default boolean isKeying()
    {
        return false;
    }

    default Map<ModelLimb, List<OrientedBB>> getOrientedBBs()
    {
        return null;
    }

    default AbstractMorph getMorph()
    {
        return null;
    }
}
