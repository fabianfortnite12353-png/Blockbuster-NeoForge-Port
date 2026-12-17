package mchorse.blockbuster.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;

public final class ModelBlockShadow
{
    public static final double FADE_DISTANCE_SQ = 256.0D;

    private ModelBlockShadow()
    {}

    public static void draw(LivingEntity entity, PoseStack matrices, MultiBufferSource vertexConsumers, double x, double y, double z, float shadowSize, float shadowOpacity, float tickDelta)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.level == null || matrices == null || vertexConsumers == null)
        {
            return;
        }

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();

        if (!shouldDraw(mc.options, dispatcher, entity, shadowSize))
        {
            return;
        }

        float alpha = opacity(dispatcher.distanceToSqr(entity.getX(), entity.getY(), entity.getZ()), shadowOpacity);

        if (alpha <= 0F)
        {
            return;
        }

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            EntityRenderDispatcher.renderShadow(matrices, vertexConsumers, entity, alpha, tickDelta, mc.level, shadowSize);
        }
        finally
        {
            matrices.popPose();
        }
    }

    public static boolean shouldDraw(Options options, EntityRenderDispatcher dispatcher, LivingEntity entity, float shadowSize)
    {
        return options != null
            && dispatcher != null
            && entity != null
            && shadowSize > 0F
            && options.entityShadows().get()
            && dispatcher.shouldRenderShadow
            && !entity.isInvisible();
    }

    public static float opacity(double squaredDistanceToCamera, float shadowOpacity)
    {
        return (float) ((1.0D - squaredDistanceToCamera / FADE_DISTANCE_SQ) * shadowOpacity);
    }
}
