package mchorse.chameleon.lib.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.chameleon.lib.data.model.ModelBone;
import mchorse.chameleon.lib.utils.MatrixStack;

public interface IChameleonRenderProcessor
{
    public boolean renderBone(VertexConsumer builder, MatrixStack stack, ModelBone bone);
}
