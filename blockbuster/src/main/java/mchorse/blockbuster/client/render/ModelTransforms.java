package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.blockbuster.api.ModelTransform;

public final class ModelTransforms
{
    private ModelTransforms()
    {}

    public static void apply(PoseStack matrices, ModelTransform transform)
    {
        applyTranslate(matrices, transform);
        applyRotate(matrices, transform);
        applyScale(matrices, transform);
    }

    public static void applyTranslate(PoseStack matrices, ModelTransform transform)
    {
        matrices.translate(transform.translate[0], transform.translate[1], transform.translate[2]);
    }

    public static void applyRotate(PoseStack matrices, ModelTransform transform)
    {
        matrices.mulPose(Axis.ZP.rotationDegrees(transform.rotate[2]));
        matrices.mulPose(Axis.YP.rotationDegrees(transform.rotate[1]));
        matrices.mulPose(Axis.XP.rotationDegrees(transform.rotate[0]));
    }

    public static void applyScale(PoseStack matrices, ModelTransform transform)
    {
        matrices.scale(transform.scale[0], transform.scale[1], transform.scale[2]);
    }
}
