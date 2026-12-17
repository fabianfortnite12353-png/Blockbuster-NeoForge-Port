package mchorse.metamorph.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.metamorph.entity.EntityMorph;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderMorph extends EntityRenderer<EntityMorph>
{
    public static final float TINT_R = 0.1F;
    public static final float TINT_G = 0.9F;
    public static final float TINT_B = 1.0F;

    public static final float MAX_ALPHA = 0.7F;

    public static final float SHADOW = 0.35F;

    public RenderMorph(EntityRendererProvider.Context context)
    {
        super(context);

        this.shadowRadius = SHADOW;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityMorph entity)
    {
        return null;
    }

    @Override
    protected boolean shouldShowName(EntityMorph entity)
    {
        return entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity;
    }

    public static float alpha(int timer, float tickDelta)
    {
        float range = (timer - tickDelta) / (float) EntityMorph.GRACE;

        float alpha = MAX_ALPHA - (range <= 0 ? 0F : range) * MAX_ALPHA;

        return alpha > MAX_ALPHA ? MAX_ALPHA : alpha;
    }

    public static float bob(float ticks)
    {
        return (float) (Math.sin(ticks / 5.0F) * 0.1F + 0.2F);
    }

    @Override
    public void render(EntityMorph entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource consumers, int light)
    {
        if (entity.morph == null)
        {
            return;
        }

        float alpha = alpha(entity.timer, tickDelta);
        float ticks = entity.tickCount + tickDelta;

        matrices.pushPose();

        matrices.translate(0, bob(ticks), 0);
        matrices.mulPose(Axis.YP.rotationDegrees(ticks * 5.0F));
        matrices.scale(alpha, alpha, alpha);

        RenderSystem.setShaderColor(TINT_R, TINT_G, TINT_B, alpha);

        try
        {
            MorphRenderPipeline.drawEntity(entity.morph, entity, matrices, consumers, light, tickDelta);

            if (consumers instanceof MultiBufferSource.BufferSource immediate)
            {
                immediate.endBatch();
            }
        }
        finally
        {
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

            matrices.popPose();
        }

        /* The label pass (EntityRenderer.render's own body). */
        super.render(entity, yaw, tickDelta, matrices, consumers, light);
    }
}
