package mchorse.metamorph.client.model.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.client.model.parsing.IModelCustom;
import mchorse.metamorph.Metamorph;
import net.minecraft.util.Mth;

public class ModelBat extends ModelCustom implements IModelCustom
{
    public ModelCustomRenderer right_wing;
    public ModelCustomRenderer right_wing_2;

    public ModelCustomRenderer left_wing;
    public ModelCustomRenderer left_wing_2;

    public float bobY;

    private boolean warned;

    public ModelBat(Model model)
    {
        super(model);
    }

    @Override
    public void onGenerated()
    {}

    @Override
    public void setRotationAngles(PoseContext context)
    {
        this.bobY = -0.4F - Mth.cos(context.ageInTicks * 0.3F) * 0.1F;

        super.setRotationAngles(context);

        if (this.right_wing == null || this.left_wing == null || this.right_wing_2 == null || this.left_wing_2 == null)
        {
            this.warnMissing();
            return;
        }

        this.right_wing.rotateAngleY = Mth.cos(context.ageInTicks * 1.3F) * (float) Math.PI * 0.25F * (0.5F + context.limbSwingAmount);
        this.left_wing.rotateAngleY = -this.right_wing.rotateAngleY;
        this.right_wing_2.rotateAngleY = this.right_wing.rotateAngleY * 0.5F;
        this.left_wing_2.rotateAngleY = -this.right_wing.rotateAngleY * 0.5F;
    }

    @Override
    public void render(PoseStack matrices, VertexConsumer consumer, float r, float g, float b, float a, int light, int overlay)
    {
        matrices.pushPose();
        matrices.translate(0.0F, this.bobY, 0.0F);
        super.render(matrices, consumer, r, g, b, a, light, overlay);
        matrices.popPose();
    }

    private void warnMissing()
    {
        if (!this.warned)
        {
            Metamorph.log("ModelBat '" + this.model.name + "' is missing a wing limb (right_wing/left_wing/right_wing_2/left_wing_2); skipping wing animation.");
            this.warned = true;
        }
    }
}
