package mchorse.blockbuster.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.blockbuster.common.tileentity.TileEntityModelSettings;
import mchorse.mclib.utils.MatrixUtils.RotationOrder;
import org.joml.Matrix4f;

public final class ModelBlockTransform
{
    public static final float CENTER_X = 0.5F;

    public static final float CENTER_Y = 0.0F;

    /** See {@link #CENTER_X}. */
    public static final float CENTER_Z = 0.5F;

    private ModelBlockTransform()
    {}

    public static float offsetX(TileEntityModelSettings settings)
    {
        return CENTER_X + settings.getX();
    }

    public static float offsetY(TileEntityModelSettings settings)
    {
        return CENTER_Y + settings.getY();
    }

    public static float offsetZ(TileEntityModelSettings settings)
    {
        return CENTER_Z + settings.getZ();
    }

    public static void place(PoseStack matrices, TileEntityModelSettings settings)
    {
        matrices.translate(offsetX(settings), offsetY(settings), offsetZ(settings));
    }

    public static Matrix4f compose(TileEntityModelSettings settings)
    {
        PoseStack matrices = new PoseStack();

        place(matrices, settings);
        apply(matrices, settings);

        return new Matrix4f(matrices.last().pose());
    }

    public static void apply(PoseStack matrices, TileEntityModelSettings settings)
    {
        apply(matrices,
            settings.getOrder(),
            settings.getRx(), settings.getRy(), settings.getRz(),
            settings.isUniform(),
            settings.getSx(), settings.getSy(), settings.getSz());
    }

    public static void apply(PoseStack matrices, RotationOrder order, float rx, float ry, float rz, boolean uniform, float sx, float sy, float sz)
    {
        if (order == RotationOrder.ZYX)
        {
            matrices.mulPose(Axis.XP.rotationDegrees(rx));
            matrices.mulPose(Axis.YP.rotationDegrees(ry));
            matrices.mulPose(Axis.ZP.rotationDegrees(rz));
        }
        else
        {
            matrices.mulPose(Axis.ZP.rotationDegrees(rz));
            matrices.mulPose(Axis.YP.rotationDegrees(ry));
            matrices.mulPose(Axis.XP.rotationDegrees(rx));
        }

        /* the uniform rendering is needed for backwards compatibility
         * with model blocks that have only sx set */
        if (uniform)
        {
            matrices.scale(sx, sx, sx);
        }
        else
        {
            matrices.scale(sx, sy, sz);
        }
    }
}
