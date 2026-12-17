package mchorse.metamorph.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

public class LayerBodyPartFeature extends RenderLayer<LivingEntity, EntityModel<LivingEntity>>
{
    public static final float PARTIAL_TICKS = 1F;

    public static final double SNEAK_OFFSET = 0.2D;

    public EntityMorph morph;

    public LayerBodyPartFeature(RenderLayerParent<LivingEntity, EntityModel<LivingEntity>> context)
    {
        super(context);
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch)
    {
        EntityMorph morph = this.morph;

        if (morph == null || matrices == null || vertexConsumers == null)
        {
            return;
        }

        boolean was = EntityMorphBodyPartPass.inPass;

        matrices.pushPose();
        EntityMorphBodyPartPass.inPass = true;

        try
        {
            if (entity != null && entity.isShiftKeyDown())
            {
                matrices.translate(0D, SNEAK_OFFSET, 0D);
            }

            EntityMorphBodyParts.render(morph, entity, this.getParentModel(), matrices, vertexConsumers, light, PARTIAL_TICKS);
        }
        finally
        {
            /* Vanilla is walking this renderer's feature list right now; a nested
             * morph must not append to it. See EntityMorphBodyPartPass.inPass. */
            EntityMorphBodyPartPass.inPass = was;
            matrices.popPose();
        }
    }
}
