package mchorse.metamorph.client.render;

import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.bodypart.BodyPart;
import mchorse.metamorph.bodypart.BodyPartRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;

public final class EntityMorphBodyParts
{
    private EntityMorphBodyParts()
    {}

    public static void render(EntityMorph morph, LivingEntity target, EntityModel<?> model, PoseStack matrices, MultiBufferSource consumers, int light, float partialTicks)
    {
        if (morph == null || model == null || matrices == null || consumers == null)
        {
            return;
        }

        List<BodyPart> parts = morph.parts.parts;

        if (parts.isEmpty())
        {
            return;
        }

        int overlay = target == null ? OverlayTexture.NO_OVERLAY : LivingEntityRenderer.getOverlayCoords(target, 0F);

        matrices.pushPose();
        MorphRenderContext.push(matrices, consumers, light, overlay, partialTicks);

        try
        {
            for (BodyPart part : parts)
            {
                List<ModelPart> path = EntityMorphLimbParts.path(model, part.limb);

                if (path == null)
                {
                    continue;
                }

                matrices.pushPose();

                try
                {
                    for (int i = 0, c = path.size(); i < c; i++)
                    {
                        path.get(i).translateAndRotate(matrices);
                    }

                    BodyPartRenderer.render(part, morph, target, partialTicks);
                }
                finally
                {
                    matrices.popPose();
                }
            }
        }
        finally
        {
            MorphRenderContext.pop();
            matrices.popPose();
        }
    }
}
