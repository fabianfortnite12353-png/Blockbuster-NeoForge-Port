package mchorse.aperture.camera;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.data.Position;
import mchorse.aperture.camera.smooth.Filter;
import mchorse.aperture.camera.smooth.SmoothCamera;
import mchorse.aperture.client.KeyboardHandler;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.aperture.utils.TimeUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.blockbuster.fabric.WorldRenderContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class CameraRenderer
{
    public static final ResourceLocation TEXTURE = new ResourceLocation(Aperture.MOD_ID, "textures/gui/fixture.png");

    private static final int FULL_BRIGHT = 0xf000f0;

    public SmoothCamera smooth = new SmoothCamera();
    public Filter roll = new Filter();
    public Filter fov = new Filter();

    /* Mouse deltas accumulated between client ticks (raw pixels) */
    private double mouseDX;
    private double mouseDY;

    /** Smooth-camera FOV override active (fov filter accelerating) */
    public boolean smoothFovActive;

    public void accumulateMouse(double dx, double dy)
    {
        this.mouseDX += dx;
        this.mouseDY += dy;
    }

    public void updateSmooth()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.player == null || !this.smooth.enabled.get())
        {
            this.mouseDX = this.mouseDY = 0;

            return;
        }

        float sensetivity = (float) (mc.options.sensitivity().get() * 0.6F + 0.2F);
        float finalSensetivity = sensetivity * sensetivity * sensetivity * 8.0F;
        float dx = (float) (this.mouseDX * finalSensetivity * 0.15F);
        float dy = (float) (this.mouseDY * finalSensetivity * 0.15F);

        this.mouseDX = this.mouseDY = 0;

        /* Updating smooth camera */
        this.smooth.update(mc.player, dx, dy);

        KeyboardHandler keys = KeyboardHandler.HANDLER;

        this.accelerateRoll(direction(keys.addRoll, keys.reduceRoll));
        this.accelerateFov(direction(keys.addFov, keys.reduceFov));
    }

    public static float direction(KeyMapping add, KeyMapping reduce)
    {
        if (add == null || reduce == null)
        {
            return 0F;
        }

        return add.isDown() ? 1 : (reduce.isDown() ? -1 : 0F);
    }

    public void accelerateRoll(float direction)
    {
        this.roll.accelerate(direction * this.roll.factor.get());
    }

    public void accelerateFov(float direction)
    {
        this.fov.accelerate(direction * this.fov.factor.get());
    }

    public float[] orientSmooth(float ticks)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.player == null || !this.smooth.enabled.get() || mc.isPaused())
        {
            return null;
        }

        /* Yaw and pitch */
        float yaw = this.smooth.getInterpYaw(ticks);
        float pitch = this.smooth.getInterpPitch(ticks);

        mc.player.setYRot(yaw);
        mc.player.setXRot(-pitch);

        mc.player.yRotO = yaw;
        mc.player.xRotO = -pitch;

        /* Roll and FOV */
        if (this.roll.acc != 0.0F)
        {
            ClientProxy.control.roll = this.roll.interpolate(ticks);
        }
        else
        {
            this.roll.set(ClientProxy.control.roll);
        }

        if (this.fov.acc != 0.0F)
        {
            this.fov.interpolate(ticks);
            this.fov.value = Mth.clamp(this.fov.value, 0.0001F, 179.9999F);

            this.smoothFovActive = true;
        }
        else
        {
            this.fov.set(mc.options.fov().get());
            this.smoothFovActive = false;
        }

        return new float[] {yaw, -pitch};
    }

    public static boolean shouldRenderProfile(CameraProfile profile, boolean running)
    {
        if (!Aperture.profileRender.get())
        {
            return false;
        }

        if (running)
        {
            return false;
        }

        return profile != null && profile.size() >= 1;
    }

    public static double pixelSize(double distance, double fov, int screenHeight, double pixels)
    {
        if (screenHeight <= 0 || distance <= 0)
        {
            return 0;
        }

        return 2.0 * distance * Math.tan(Math.toRadians(fov) / 2.0) / screenHeight * pixels;
    }

    public static String durationLabel(long duration)
    {
        return TimeUtils.formatTime(duration) + (Aperture.editorSeconds.get() ? "s" : "t");
    }

    public void onLastRender(WorldRenderContext context)
    {
        CameraRunner runner = ClientProxy.runner;
        CameraProfile profile = ClientProxy.control.currentProfile;

        if (!shouldRenderProfile(profile, runner.isRunning()))
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc == null || context.camera() == null)
        {
            return;
        }

        MultiBufferSource consumers = context.consumers();

        if (consumers == null)
        {
            consumers = mc.renderBuffers().bufferSource();
        }

        ProfileRenderGeometry geometry = ProfileRenderGeometry.build(profile);

        PoseStack matrices = context.matrixStack();
        Vec3 camera = context.camera().getPosition();

        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        this.drawLines(matrices, consumers, geometry);
        this.drawAnchors(mc, matrices, consumers, geometry, camera);
        this.drawCards(mc, matrices, consumers, geometry);
        this.drawPathPoints(mc, matrices, consumers, geometry);

        matrices.popPose();

        if (consumers instanceof MultiBufferSource.BufferSource immediate)
        {
            immediate.endBatch();
        }
    }

    private void drawLines(PoseStack matrices, MultiBufferSource consumers, ProfileRenderGeometry geometry)
    {
        if (geometry.lines.size() < 2)
        {
            return;
        }

        VertexConsumer buffer = consumers.getBuffer(RenderType.lines());
        PoseStack.Pose entry = matrices.last();

        for (int i = 0; i + 1 < geometry.lines.size(); i += 2)
        {
            ProfileRenderGeometry.LineVertex a = geometry.lines.get(i);
            ProfileRenderGeometry.LineVertex b = geometry.lines.get(i + 1);

            float nx = (float) (b.x - a.x);
            float ny = (float) (b.y - a.y);
            float nz = (float) (b.z - a.z);
            float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);

            if (length == 0)
            {
                nx = 0;
                ny = 1;
                nz = 0;
            }
            else
            {
                nx /= length;
                ny /= length;
                nz /= length;
            }

            buffer.addVertex(entry.pose(), (float) a.x, (float) a.y, (float) a.z).setColor(a.r, a.g, a.b, a.a).setNormal(entry, nx, ny, nz);
            buffer.addVertex(entry.pose(), (float) b.x, (float) b.y, (float) b.z).setColor(b.r, b.g, b.b, b.a).setNormal(entry, nx, ny, nz);
        }
    }

    private void drawAnchors(Minecraft mc, PoseStack matrices, MultiBufferSource consumers, ProfileRenderGeometry geometry, Vec3 camera)
    {
        if (geometry.anchors.isEmpty())
        {
            return;
        }

        VertexConsumer buffer = consumers.getBuffer(RenderType.debugQuads());
        double fov = mc.options == null ? 70 : mc.options.fov().get();
        int height = mc.getWindow() == null ? 0 : mc.getWindow().getGuiScaledHeight();

        for (ProfileRenderGeometry.Anchor anchor : geometry.anchors)
        {
            double distance = Math.sqrt(camera.distanceToSqr(anchor.x, anchor.y, anchor.z));

            double outer = pixelSize(distance, fov, height, ProfileRenderGeometry.ANCHOR_OUTER_PIXELS);
            double inner = pixelSize(distance, fov, height, ProfileRenderGeometry.ANCHOR_INNER_PIXELS);

            matrices.pushPose();
            matrices.translate(anchor.x, anchor.y, anchor.z);
            this.billboard(matrices);

            this.colorQuad(buffer, matrices, (float) (outer / 2), 0, 0, 0);
            this.colorQuad(buffer, matrices, (float) (inner / 2), 1, 1, 1);

            matrices.popPose();
        }
    }

    private void drawCards(Minecraft mc, PoseStack matrices, MultiBufferSource consumers, ProfileRenderGeometry geometry)
    {
        net.minecraft.resources.ResourceLocation texture = TEXTURE.toIdentifier();

        for (ProfileRenderGeometry.Card card : geometry.cards)
        {
            matrices.pushPose();
            matrices.translate(card.x, card.y, card.z);
            this.billboard(matrices);

            this.texturedQuad(consumers.getBuffer(RenderType.text(texture)), matrices, ProfileRenderGeometry.CARD_SIZE, 0F, 16F / 34F, 0F, 1F, card.r, card.g, card.b, 0.8F);

            matrices.mulPose(Axis.ZP.rotationDegrees(180));
            matrices.scale(0.05F, 0.05F, 0.05F);
            matrices.translate(0, -3.5, -0.1);

            String indexString = String.valueOf(card.index);
            String durationString = durationLabel(card.duration);

            this.text(mc, matrices, consumers, indexString);

            matrices.translate(0, -13, 0);
            matrices.scale(0.5F, 0.5F, 0.5F);

            this.text(mc, matrices, consumers, durationString);

            matrices.popPose();
        }
    }

    private void drawPathPoints(Minecraft mc, PoseStack matrices, MultiBufferSource consumers, ProfileRenderGeometry geometry)
    {
        net.minecraft.resources.ResourceLocation texture = TEXTURE.toIdentifier();

        for (ProfileRenderGeometry.PathPoint point : geometry.points)
        {
            matrices.pushPose();
            matrices.translate(point.x, point.y, point.z);
            this.billboard(matrices);

            this.texturedQuad(consumers.getBuffer(RenderType.text(texture)), matrices, ProfileRenderGeometry.POINT_SIZE, 32F / 34F, 1F, 0F, 2F / 16F, 1, 1, 1, 1);

            matrices.mulPose(Axis.ZP.rotationDegrees(180));
            matrices.scale(0.03F, 0.03F, 0.03F);
            matrices.translate(0, -3.5, -0.1);
            matrices.translate(0, -12, 0);

            this.text(mc, matrices, consumers, String.valueOf(point.index));

            matrices.popPose();
        }
    }

    private void billboard(PoseStack matrices)
    {
        Minecraft mc = Minecraft.getInstance();
        float yaw = 0;
        float pitch = 0;

        if (mc != null && mc.screen instanceof GuiCameraEditor)
        {
            Position position = ClientProxy.getCameraEditor().position;

            yaw = position.angle.yaw;
            pitch = position.angle.pitch;
        }
        else if (mc != null && mc.gameRenderer != null && mc.gameRenderer.getMainCamera() != null)
        {
            yaw = mc.gameRenderer.getMainCamera().getYRot();
            pitch = mc.gameRenderer.getMainCamera().getXRot();
        }

        matrices.mulPose(Axis.YP.rotationDegrees(-yaw));
        matrices.mulPose(Axis.XP.rotationDegrees(pitch));
    }

    private void texturedQuad(VertexConsumer buffer, PoseStack matrices, float factor, float u1, float u2, float v1, float v2, float r, float g, float b, float a)
    {
        Matrix4f matrix = matrices.last().pose();

        buffer.addVertex(matrix, -factor, -factor, 0).setColor(r, g, b, a).setUv(u2, v2).setLight(FULL_BRIGHT);
        buffer.addVertex(matrix, -factor, factor, 0).setColor(r, g, b, a).setUv(u2, v1).setLight(FULL_BRIGHT);
        buffer.addVertex(matrix, factor, factor, 0).setColor(r, g, b, a).setUv(u1, v1).setLight(FULL_BRIGHT);
        buffer.addVertex(matrix, factor, -factor, 0).setColor(r, g, b, a).setUv(u1, v2).setLight(FULL_BRIGHT);
    }

    private void colorQuad(VertexConsumer buffer, PoseStack matrices, float factor, float r, float g, float b)
    {
        Matrix4f matrix = matrices.last().pose();

        buffer.addVertex(matrix, -factor, -factor, 0).setColor(r, g, b, 1F);
        buffer.addVertex(matrix, -factor, factor, 0).setColor(r, g, b, 1F);
        buffer.addVertex(matrix, factor, factor, 0).setColor(r, g, b, 1F);
        buffer.addVertex(matrix, factor, -factor, 0).setColor(r, g, b, 1F);
    }

    private void text(Minecraft mc, PoseStack matrices, MultiBufferSource consumers, String string)
    {
        if (mc.font == null)
        {
            return;
        }

        int width = mc.font.width(string) / 2;

        mc.font.drawInBatch(string, -width, 0, -1, false, matrices.last().pose(), consumers, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
    }
}
