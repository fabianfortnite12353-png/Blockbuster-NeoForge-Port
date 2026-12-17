package mchorse.mclib.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import mchorse.mclib.utils.Color;
import mchorse.mclib.utils.RenderingUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;

import javax.vecmath.Matrix4d;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;

public final class RenderingUtilsClient
{
    private RenderingUtilsClient()
    {}

    public static void blockBrightnessQuarterTurn(PoseStack matrices)
    {
        matrices.mulPose(Axis.YP.rotationDegrees(90.0F));
    }

    public static Vector3f worldPosition(PoseStack matrices)
    {
        Camera camera = camera();

        if (matrices == null || camera == null)
        {
            return null;
        }

        org.joml.Matrix4f m = matrices.last().pose();
        org.joml.Vector3f translation = new org.joml.Vector3f(-m.m30(), m.m31(), -m.m32());

        camera.rotation().transform(translation);

        Vec3 position = camera.getPosition();

        return new Vector3f(
            (float) (position.x + translation.x),
            (float) (position.y + translation.y),
            (float) (position.z + translation.z));
    }

    public static void applyFacingRotation(PoseStack matrices, RenderingUtils.Facing facing, Vector3f position, Vector3f direction)
    {
        Camera camera = camera();

        if (matrices == null || camera == null)
        {
            return;
        }

        Vec3 pos = camera.getPosition();
        Vector3f target = position == null ? new Vector3f() : position;

        multiply(matrices, RenderingUtils.facingRotation(facing, target, direction,
            camera.getYRot(), camera.getXRot(), pos.x, pos.y, pos.z));
    }

    public static void applyRevertRotationScale(PoseStack matrices)
    {
        Camera camera = camera();

        if (matrices == null || camera == null)
        {
            return;
        }

        org.joml.Matrix4f world = new org.joml.Matrix4f().rotation(camera.rotation()).rotateY((float) Math.PI).mul(matrices.last().pose());

        multiply(matrices, RenderingUtils.revertRotationScale(new Matrix4d(toVecmath(world))));
    }

    public static void renderImage(PoseStack matrices, MultiBufferSource consumers, ResourceLocation image, float scale, Color color, int light, int overlay, boolean depth)
    {
        if (matrices == null || consumers == null || image == null)
        {
            return;
        }

        VertexConsumer buffer = consumers.getBuffer(McLibRenderLayers.picture(image, false, depth));
        org.joml.Matrix4f matrix = matrices.last().pose();

        float width = scale * (mirrored() ? -1.0F : 1.0F) * 0.5F;
        float height = scale * 0.5F;

        /* Frontface */
        vertex(buffer, matrix, -width, height, 0, 0, color, light, overlay);
        vertex(buffer, matrix, -width, -height, 0, 1, color, light, overlay);
        vertex(buffer, matrix, width, -height, 1, 1, color, light, overlay);
        vertex(buffer, matrix, width, height, 1, 0, color, light, overlay);

        /* Backface */
        vertex(buffer, matrix, width, height, 1, 0, color, light, overlay);
        vertex(buffer, matrix, width, -height, 1, 1, color, light, overlay);
        vertex(buffer, matrix, -width, -height, 0, 1, color, light, overlay);
        vertex(buffer, matrix, -width, height, 0, 0, color, light, overlay);
    }

    private static void vertex(VertexConsumer buffer, org.joml.Matrix4f matrix, float x, float y, float u, float v, Color color, int light, int overlay)
    {
        buffer.addVertex(matrix, x, y, 0.0F)
            .setColor(color.r, color.g, color.b, color.a)
            .setUv(u, v)
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(0.0F, 1.0F, 0.0F);
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static void renderCircle(PoseStack matrices, MultiBufferSource consumers, Vector3d center, Vector3d normal, double radius, int divisions, Color color, double thickness, boolean depth)
    {
        renderCircleDotted(matrices, consumers, center, normal, radius, divisions, color, thickness, 0, depth);
    }

    public static void renderCircleDotted(PoseStack matrices, MultiBufferSource consumers, Vector3d center, Vector3d normal, double radius, int divisions, Color color, double thickness, int skipDivision, boolean depth)
    {
        renderLines(matrices, consumers, RenderingUtils.circleVertices(center, normal, radius, divisions, skipDivision), color, thickness, depth);
    }

    public static void renderLines(PoseStack matrices, MultiBufferSource consumers, List<Vector3d> vertices, Color color, double thickness, boolean depth)
    {
        emit(matrices, consumers, McLibRenderLayers.lines(thickness, depth), vertices, color, 2);
    }

    public static void renderLineStrip(PoseStack matrices, MultiBufferSource consumers, List<Vector3d> vertices, Color color, double thickness, boolean depth)
    {
        emit(matrices, consumers, McLibRenderLayers.lineStrip(thickness, depth), vertices, color, 2);
    }

    private static void emit(PoseStack matrices, MultiBufferSource consumers, RenderType layer, List<Vector3d> vertices, Color color, int minimum)
    {
        if (matrices == null || consumers == null || vertices == null || vertices.size() < minimum)
        {
            return;
        }

        VertexConsumer buffer = consumers.getBuffer(layer);
        org.joml.Matrix4f matrix = matrices.last().pose();

        for (Vector3d vertex : vertices)
        {
            buffer.addVertex(matrix, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                .setColor(color.r, color.g, color.b, color.a);
        }
    }

    public static boolean mirrored()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc != null && mc.options != null && mc.options.getCameraType() == CameraType.THIRD_PERSON_FRONT;
    }

    public static void multiply(PoseStack matrices, Matrix4f matrix)
    {
        org.joml.Matrix4f joml = toJoml(matrix);

        matrices.last().pose().mul(joml);
        matrices.last().normal().mul(new Matrix3f(joml));
    }

    public static Matrix4f toVecmath(org.joml.Matrix4f m)
    {
        return new Matrix4f(
            m.m00(), m.m10(), m.m20(), m.m30(),
            m.m01(), m.m11(), m.m21(), m.m31(),
            m.m02(), m.m12(), m.m22(), m.m32(),
            m.m03(), m.m13(), m.m23(), m.m33());
    }

    public static org.joml.Matrix4f toJoml(Matrix4f m)
    {
        return new org.joml.Matrix4f(
            m.m00, m.m10, m.m20, m.m30,
            m.m01, m.m11, m.m21, m.m31,
            m.m02, m.m12, m.m22, m.m32,
            m.m03, m.m13, m.m23, m.m33);
    }

    private static Camera camera()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.gameRenderer == null)
        {
            return null;
        }

        Camera camera = mc.gameRenderer.getMainCamera();

        return camera != null && camera.isInitialized() ? camera : null;
    }
}
