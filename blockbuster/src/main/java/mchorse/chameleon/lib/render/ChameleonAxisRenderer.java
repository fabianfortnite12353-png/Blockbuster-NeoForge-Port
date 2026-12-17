package mchorse.chameleon.lib.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.chameleon.lib.data.model.ModelBone;
import mchorse.chameleon.lib.utils.MatrixStack;
import mchorse.mclib.client.Draw;

public class ChameleonAxisRenderer implements IChameleonRenderProcessor
{
    private com.mojang.blaze3d.vertex.PoseStack matrices;

    public void setMatrices(com.mojang.blaze3d.vertex.PoseStack matrices)
    {
        this.matrices = matrices;
    }

    @Override
    public boolean renderBone(VertexConsumer builder, MatrixStack stack, ModelBone bone)
    {
        if (this.matrices == null)
        {
            return false;
        }

        this.matrices.pushPose();
        ChameleonPostRenderer.multiplyMatrix(stack, bone, this.matrices);

        Draw.axis(this.matrices, 0.2F);

        this.matrices.popPose();

        return false;
    }
}
