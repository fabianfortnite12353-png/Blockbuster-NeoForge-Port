package mchorse.blockbuster_pack.client.render;

import mchorse.blockbuster.client.render.ModelTransforms;
import mchorse.blockbuster.client.textures.GifTexture;
import mchorse.blockbuster.client.textures.TextureSizes;
import mchorse.blockbuster_pack.morphs.ImageMorph;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.render.McLibRenderLayers;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.Color;
import mchorse.mclib.utils.Interpolations;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import mchorse.vanilla_pack.render.CachedExtrusion;
import mchorse.vanilla_pack.render.ItemExtruder;
import mchorse.vanilla_pack.render.VanillaPackMorphRenderers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4d;

public class ImageMorphRenderer implements IMorphRenderer<ImageMorph>
{
    public static final float GUI_SCALE = 1.5F;

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(ImageMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        if (morph.texture == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        updateAnimation(morph, partialTicks);

        PoseStack matrices = context.matrices;
        boolean defaultPose = morph.image.pose.isDefault();
        int light = VanillaPackMorphRenderers.lightOf(morph.lighting, context.light);

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            if (!defaultPose)
            {
                ModelTransforms.applyTranslate(matrices, morph.image.pose);
            }

            Vector3f position = RenderingUtilsClient.worldPosition(matrices);

            if (morph.removeParentScaleRotation)
            {
                RenderingUtilsClient.applyRevertRotationScale(matrices);
            }

            if (morph.billboard)
            {
                RenderingUtilsClient.applyFacingRotation(matrices, morph.facing, position, null);
                matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));
            }

            if (!defaultPose)
            {
                ModelTransforms.applyRotate(matrices, morph.image.pose);
            }

            if (!morph.billboard)
            {
                float entityPitch = Interpolations.lerp(entity.xRotO, entity.getXRot(), partialTicks);

                matrices.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
                matrices.mulPose(Axis.XP.rotationDegrees(180.0F - entityPitch));
            }

            if (!defaultPose)
            {
                ModelTransforms.applyScale(matrices, morph.image.pose);
            }

            this.renderPicture(morph, matrices, context.consumers, light, context.overlay, 1F, entity.tickCount, partialTicks);
        }
        finally
        {
            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(ImageMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (dc == null || mc == null || morph.texture == null)
        {
            return;
        }

        float partialTicks = mc.getTimer().getGameTimeDeltaPartialTick(false);

        updateAnimation(morph, partialTicks);

        PoseStack matrices = dc.pose();
        MultiBufferSource.BufferSource consumers = dc.bufferSource();

        matrices.pushPose();

        try
        {
            matrices.translate(x, y - scale / 2, 0);
            matrices.last().pose().mul(new Matrix4f().scaling(-GUI_SCALE, GUI_SCALE, GUI_SCALE));

            this.renderPicture(morph, matrices, consumers, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                scale, player == null ? 0 : player.tickCount, partialTicks);

            consumers.endBatch();
        }
        finally
        {
            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Shared body                                                           */
    /* --------------------------------------------------------------------- */

    protected void renderPicture(ImageMorph morph, PoseStack matrices, MultiBufferSource consumers, int light, int overlay, float scale, int ticks, float partialTicks)
    {
        ResourceLocation texture = GifTexture.resolveFrame(morph.texture.toIdentifier(), ticks, partialTicks);

        float w = TextureSizes.width(texture);
        float h = TextureSizes.height(texture);

        if (morph.thickness)
        {
            this.renderExtrusion(morph, matrices, consumers, light, overlay, w, h);

            return;
        }

        if (w <= 0 || h <= 0)
        {
            return;
        }

        ImageMorph.Geometry geometry = ImageMorph.computeGeometry(
            morph.image.crop.x, morph.image.crop.y, morph.image.crop.z, morph.image.crop.w,
            w, h, morph.resizeCrop, scale);

        Vector4d uv = geometry.uv;
        Vector4d pos = geometry.pos;
        Color color = morph.image.color;
        float[] normal = normalOf(morph.shaded, false);
        float[] backNormal = normalOf(morph.shaded, true);

        VertexConsumer buffer = consumers.getBuffer(McLibRenderLayers.picture(texture, morph.keying));
        Matrix4f matrix = matrices.last().pose();

        /* By default the pos is (0.5, -0.5, -0.5, 0.5) */

        /* Frontface */
        this.vertex(buffer, matrix, morph, pos.x, pos.z, uv.x, uv.z, w, h, color, light, overlay, normal);
        this.vertex(buffer, matrix, morph, pos.x, pos.w, uv.x, uv.w, w, h, color, light, overlay, normal);
        this.vertex(buffer, matrix, morph, pos.y, pos.w, uv.y, uv.w, w, h, color, light, overlay, normal);
        this.vertex(buffer, matrix, morph, pos.y, pos.z, uv.y, uv.z, w, h, color, light, overlay, normal);

        /* Backface */
        this.vertex(buffer, matrix, morph, pos.x, pos.z, uv.x, uv.z, w, h, color, light, overlay, backNormal);
        this.vertex(buffer, matrix, morph, pos.y, pos.z, uv.y, uv.z, w, h, color, light, overlay, backNormal);
        this.vertex(buffer, matrix, morph, pos.y, pos.w, uv.y, uv.w, w, h, color, light, overlay, backNormal);
        this.vertex(buffer, matrix, morph, pos.x, pos.w, uv.x, uv.w, w, h, color, light, overlay, backNormal);
    }

    protected void renderExtrusion(ImageMorph morph, PoseStack matrices, MultiBufferSource consumers, int light, int overlay, float ow, float oh)
    {
        CachedExtrusion extrusion = ItemExtruder.extrude(morph.texture.toIdentifier());

        if (extrusion == null)
        {
            return;
        }

        matrices.pushPose();

        try
        {
            matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));

            CachedExtrusion.IUVTransform uv = null;

            if (hasTextureMatrix(morph) && ow > 0 && oh > 0)
            {
                uv = (u, v, out) ->
                {
                    double[] transformed = ImageMorph.transformUV(u, v, morph.image.x, morph.image.y, ow, oh, morph.image.rotation);

                    out[0] = (float) transformed[0];
                    out[1] = (float) transformed[1];
                };
            }

            extrusion.emit(consumers.getBuffer(McLibRenderLayers.extrusion(extrusion.texture, morph.keying)),
                matrices.last(), light, overlay, 1F, 1F, 1F, 1F, uv);
        }
        finally
        {
            matrices.popPose();
        }
    }

    private void vertex(VertexConsumer buffer, Matrix4f matrix, ImageMorph morph, double x, double y, double u, double v, float ow, float oh, Color color, int light, int overlay, float[] normal)
    {
        if (hasTextureMatrix(morph))
        {
            double[] transformed = ImageMorph.transformUV(u, v, morph.image.x, morph.image.y, ow, oh, morph.image.rotation);

            u = transformed[0];
            v = transformed[1];
        }

        buffer.addVertex(matrix, (float) x, (float) y, 0.0F)
            .setColor(color.r, color.g, color.b, color.a)
            .setUv((float) u, (float) v)
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(normal[0], normal[1], normal[2]);
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static float[] normalOf(boolean shaded, boolean back)
    {
        if (!shaded)
        {
            return new float[] {0.0F, 1.0F, 0.0F};
        }

        return new float[] {0.0F, 0.0F, back ? -1.0F : 1.0F};
    }

    public static boolean hasTextureMatrix(ImageMorph morph)
    {
        return morph.image.x != 0 || morph.image.y != 0 || morph.image.rotation != 0;
    }

    public static void updateAnimation(ImageMorph morph, float partialTicks)
    {
        morph.image.from(morph);

        if (morph.animation.isInProgress())
        {
            morph.animation.apply(morph.image, partialTicks);
        }
    }
}
