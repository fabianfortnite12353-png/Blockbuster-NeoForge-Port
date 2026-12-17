package mchorse.metamorph.client.model.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.client.model.parsing.IModelCustom;
import net.minecraft.util.Mth;

public class ModelGhast extends ModelCustom implements IModelCustom
{
    public ModelCustomRenderer left_arm;
    public ModelCustomRenderer right_arm;
    public ModelCustomRenderer arm_1;
    public ModelCustomRenderer arm_2;
    public ModelCustomRenderer arm_3;
    public ModelCustomRenderer arm_4;
    public ModelCustomRenderer arm_5;
    public ModelCustomRenderer arm_6;
    public ModelCustomRenderer arm_7;

    public ModelCustomRenderer[] tentacles;

    public ModelGhast(Model model)
    {
        super(model);
    }

    @Override
    public void onGenerated()
    {
        this.tentacles = new ModelCustomRenderer[] {left_arm, right_arm, arm_1, arm_2, arm_3, arm_4, arm_5, arm_6, arm_7};
    }

    @Override
    public void setRotationAngles(PoseContext context)
    {
        for (ModelCustomRenderer limb : this.limbs)
        {
            this.applyLimbPose(limb);
        }

        for (int i = 0; i < this.tentacles.length; ++i)
        {
            if (this.tentacles[i] == null)
            {
                continue;
            }

            this.tentacles[i].rotateAngleX = 0.2F * Mth.sin(context.ageInTicks * 0.3F + (float) i) + 0.4F;
        }
    }

    @Override
    public void render(PoseStack matrices, VertexConsumer consumer, float r, float g, float b, float a, int light, int overlay)
    {
        matrices.pushPose();
        matrices.translate(0.0F, 0.6F, 0.0F);
        super.render(matrices, consumer, r, g, b, a, light, overlay);
        matrices.popPose();
    }
}
