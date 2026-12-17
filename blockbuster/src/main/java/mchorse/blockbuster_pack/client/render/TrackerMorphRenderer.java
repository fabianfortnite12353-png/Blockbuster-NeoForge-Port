package mchorse.blockbuster_pack.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mchorse.aperture.camera.CameraExporter;
import mchorse.blockbuster.client.render.Nameplate;
import mchorse.blockbuster_pack.morphs.TrackerMorph;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.awt.Color;

public class TrackerMorphRenderer implements IMorphRenderer<TrackerMorph>
{
    public static final double LINE_WIDTH = 5D;

    public static final int POINT_OUTER = 12;
    public static final int POINT_INNER = 10;

    public static final int HUE_PERIOD = 50;

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(TrackerMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        PoseStack matrices = context.matrices;
        MultiBufferSource consumers = context.consumers;

        if (matrices == null || consumers == null)
        {
            this.track(morph, entity, x, y, z, entityYaw, partialTicks, null);

            return;
        }

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            if (isVisible(morph))
            {
                this.renderPointer(morph, matrices, consumers, context.light);

                if (!morph.hidden)
                {
                    this.renderLabel(morph, matrices, consumers, context.light);
                }
            }

            this.track(morph, entity, x, y, z, entityYaw, partialTicks, matrices);
        }
        finally
        {
            matrices.popPose();
        }
    }

    public static boolean isVisible(TrackerMorph morph)
    {
        Minecraft mc = Minecraft.getInstance();
        boolean hud = mc == null || mc.options == null || !mc.options.hideGui;

        return (hud && !morph.hidden) || GuiModelRenderer.isRendering();
    }

    private void track(TrackerMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, PoseStack matrices)
    {
        if (morph.tracker == null)
        {
            return;
        }

        CameraExporter.currentTransformation = transformation(matrices);
        currentMatrices = matrices;

        try
        {
            morph.tracker.track(entity, x, y, z, entityYaw, partialTicks);
        }
        finally
        {
            CameraExporter.currentTransformation = null;
            currentMatrices = null;
        }
    }

    private static PoseStack currentMatrices;

    public static PoseStack currentMatrices()
    {
        return currentMatrices;
    }

    static MatrixUtils.Transformation transformation(PoseStack matrices)
    {
        if (matrices == null)
        {
            return null;
        }

        return MatrixUtils.extractTransformations(MatrixUtils.matrix, RenderingUtilsClient.toVecmath(matrices.last().pose()));
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(TrackerMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (dc == null || mc == null || mc.font == null)
        {
            return;
        }

        morph.renderTimer++;

        PoseStack matrices = dc.pose();
        MultiBufferSource.BufferSource consumers = dc.bufferSource();

        matrices.pushPose();

        try
        {
            matrices.translate(x, y - 15, 0);

            matrices.pushPose();

            try
            {
                matrices.translate(-5, 0, 0);
                matrices.mulPose(Axis.XN.rotationDegrees(45.0F));
                matrices.mulPose(Axis.YN.rotationDegrees(45.0F));
                matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));
                matrices.mulPose(Axis.YN.rotationDegrees(90.0F));
                matrices.scale(scale * 2, scale * 2, scale * 2);

                this.renderPointerArms(morph, matrices, consumers);
            }
            finally
            {
                matrices.popPose();
            }

            consumers.endBatch();

            /* The pointer's origin is its own translation, so the screen-space
             * dot goes straight there rather than through a billboard. */
            dc.fill(-5 - POINT_OUTER / 2, -POINT_OUTER / 2, -5 + POINT_OUTER / 2, POINT_OUTER / 2, 0xff000000);
            dc.fill(-5 - POINT_INNER / 2, -POINT_INNER / 2, -5 + POINT_INNER / 2, POINT_INNER / 2, 0xffffffff);

            Font font = mc.font;
            String name = trackerName(morph);

            dc.drawString(font, name, -font.width(name) / 2, 5, 0xffffffff, false);

            /* Same reason as the pointer's own flush above: the next cell in the
             * morph list draws its background over unflushed text */
            GuiDraw.flush();
        }
        finally
        {
            matrices.popPose();
        }
    }

    public static String trackerName(TrackerMorph morph)
    {
        if (morph.tracker != null && morph.tracker.name != null && !morph.tracker.name.isEmpty())
        {
            return morph.tracker.name;
        }

        return I18n.get("blockbuster.gui.tracker_morph.name");
    }

    /* --------------------------------------------------------------------- */
    /* Pointer + label                                                       */
    /* --------------------------------------------------------------------- */

    private void renderPointer(TrackerMorph morph, PoseStack matrices, MultiBufferSource consumers, int light)
    {
        this.renderPointerArms(morph, matrices, consumers);
        this.renderPoint(matrices, consumers);
    }

    private void renderPointerArms(TrackerMorph morph, PoseStack matrices, MultiBufferSource consumers)
    {
        morph.renderTimer %= HUE_PERIOD;

        int rgb = hue(morph.renderTimer, 0F);
        int rgb2 = hue(morph.renderTimer, 0.5F);

        VertexConsumer buffer = consumers.getBuffer(RenderType.debugLineStrip(LINE_WIDTH));
        Matrix4f matrix = matrices.last().pose();

        buffer.addVertex(matrix, 0F, 0F, 1F).setColor(rgb >> 16 & 0xff, rgb >> 8 & 0xff, rgb & 0xff, 255);
        buffer.addVertex(matrix, 0F, 0F, 0F).setColor(0, 0, 0, 255);
        buffer.addVertex(matrix, 0F, 0.5F, 0F).setColor(rgb2 >> 16 & 0xff, rgb2 >> 8 & 0xff, rgb2 & 0xff, 255);
    }

    public static int hue(int timer, float shift)
    {
        return Color.HSBtoRGB(timer / (float) HUE_PERIOD + shift, 1.0F, 1.0F);
    }

    private void renderPoint(PoseStack matrices, MultiBufferSource consumers)
    {
        Matrix4f view = viewMatrix();

        if (view == null)
        {
            return;
        }

        Matrix4f model = matrices.last().pose();
        Vector3f origin = new Matrix4f(view).mul(model).transformPosition(new Vector3f());
        Matrix4f matrix = new Matrix4f(view).invert().translate(origin);
        float unit = pixelSize(RenderSystem.getProjectionMatrix(), origin.z, viewportHeight());

        VertexConsumer buffer = consumers.getBuffer(RenderType.debugQuads());

        this.quad(buffer, matrix, POINT_OUTER * unit, 0, 0, 0);
        this.quad(buffer, matrix, POINT_INNER * unit, 255, 255, 255);
    }

    private static Matrix4f viewMatrix()
    {
        try
        {
            return RenderSystem.getModelViewMatrix();
        }
        catch (Throwable t)
        {
            return null;
        }
    }

    public static float pixelSize(Matrix4f projection, float eyeZ, int height)
    {
        if (projection == null || height <= 0 || projection.m11() == 0F)
        {
            return 0F;
        }

        float pixel = 2F / (Math.abs(projection.m11()) * height);

        return projection.m23() == 0F ? pixel : pixel * Math.abs(eyeZ);
    }

    private static int viewportHeight()
    {
        try
        {
            int[] viewport = new int[4];

            org.lwjgl.opengl.GL11.glGetIntegerv(org.lwjgl.opengl.GL11.GL_VIEWPORT, viewport);

            return viewport[3];
        }
        catch (Throwable t)
        {
            return 0;
        }
    }

    private void quad(VertexConsumer buffer, Matrix4f matrix, float size, int r, int g, int b)
    {
        float h = size / 2F;

        buffer.addVertex(matrix, -h, -h, 0F).setColor(r, g, b, 255);
        buffer.addVertex(matrix, -h, h, 0F).setColor(r, g, b, 255);
        buffer.addVertex(matrix, h, h, 0F).setColor(r, g, b, 255);
        buffer.addVertex(matrix, h, -h, 0F).setColor(r, g, b, 255);
    }

    private void renderLabel(TrackerMorph morph, PoseStack matrices, MultiBufferSource consumers, int light)
    {
        if (morph.tracker == null)
        {
            return;
        }

        Nameplate.draw(matrices, consumers, morph.tracker.name, Nameplate.defaultShift(), false, light);
    }
}
