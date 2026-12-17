package mchorse.metamorph.client.model.custom;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.client.model.parsing.IModelCustom;
import mchorse.metamorph.Metamorph;
import net.minecraft.util.Mth;

public class ModelGuardian extends ModelCustom implements IModelCustom
{
    public ModelCustomRenderer eye;

    public ModelCustomRenderer tail_1;
    public ModelCustomRenderer tail_2;
    public ModelCustomRenderer tail_3;
    public ModelCustomRenderer tail_end;

    private boolean warned;

    public ModelGuardian(Model model)
    {
        super(model);
    }

    @Override
    public void onGenerated()
    {}

    @Override
    public void setRotationAngles(PoseContext context)
    {
        super.setRotationAngles(context);

        if (this.eye == null || this.tail_1 == null || this.tail_2 == null || this.tail_3 == null)
        {
            this.warnMissing();
            return;
        }

        /* Make eye look up and down */
        this.eye.rotationPointY += context.headPitch / 90;

        float limbSwingAmount = (float) (context.limbSwingAmount + 0.1);

        /* Make tail look cool */
        this.tail_1.rotateAngleY = limbSwingAmount * Mth.sin(context.ageInTicks / 2) * (float) Math.PI * 0.1F;
        this.tail_2.rotateAngleY = limbSwingAmount * Mth.sin(context.ageInTicks / 2) * (float) Math.PI * 0.075F;
        this.tail_3.rotateAngleY = limbSwingAmount * Mth.sin(context.ageInTicks / 2) * (float) Math.PI * 0.05F;
    }

    private void warnMissing()
    {
        if (!this.warned)
        {
            Metamorph.log("ModelGuardian '" + this.model.name + "' is missing eye/tail_1..3; skipping guardian animation.");
            this.warned = true;
        }
    }
}
