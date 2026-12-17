package mchorse.chameleon.lib.render;

import mchorse.chameleon.lib.data.model.ModelBone;
import mchorse.chameleon.lib.utils.MatrixStack;
import mchorse.mclib.client.render.RenderingUtilsClient;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;

public class ChameleonPostRenderer implements IChameleonRenderProcessor
{
    private static Matrix4f matrix = new Matrix4f();

    private String boneName = "";

    private com.mojang.blaze3d.vertex.PoseStack matrices;

    /**
     * Multiply given matrix stack onto the vanilla matrix stack
     */
    public static void multiplyMatrix(MatrixStack stack, ModelBone bone, com.mojang.blaze3d.vertex.PoseStack matrices)
    {
        matrix.set(stack.getModelMatrix());

        RenderingUtilsClient.multiply(matrices, matrix);

        Vector3f pivot = bone.initial.translate;

        matrices.translate(pivot.x / 16F, pivot.y / 16F, pivot.z / 16F);
    }

    public void setBoneName(String boneName)
    {
        this.boneName = boneName;
    }

    public void setMatrices(com.mojang.blaze3d.vertex.PoseStack matrices)
    {
        this.matrices = matrices;
    }

    @Override
    public boolean renderBone(VertexConsumer builder, MatrixStack stack, ModelBone bone)
    {
        if (bone.id.equals(this.boneName))
        {
            multiplyMatrix(stack, bone, this.matrices);

            return true;
        }

        return false;
    }
}
