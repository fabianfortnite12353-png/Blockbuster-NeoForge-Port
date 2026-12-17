package mchorse.metamorph.client.model.custom;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.client.model.parsing.IModelCustom;
import mchorse.metamorph.Metamorph;

public class ModelSquid extends ModelCustom implements IModelCustom
{
    public ModelCustomRenderer head;

    private boolean warned;

    public ModelSquid(Model model)
    {
        super(model);
    }

    @Override
    public void onGenerated()
    {}

    @Override
    public void setRotationAngles(PoseContext context)
    {
        float pi = (float) Math.PI;
        float limbSwing = context.limbSwing;
        boolean inWater = context.inWater;

        if (this.head == null)
        {
            this.warnMissing();
        }
        else
        {
            this.head.rotateAngleX = 0;
        }

        for (ModelCustomRenderer limb : this.limbs)
        {
            this.applyLimbPose(limb);

            if (limb == this.head)
            {
                continue;
            }

            limb.rotateAngleX = pi / 8 + (float) Math.sin(limbSwing / (inWater ? 4 : 2)) * pi / 8;
        }

        if (inWater && this.head != null)
        {
            this.head.rotateAngleX = pi / 2 + (float) Math.sin(limbSwing / 6) * pi / 16;
        }
    }

    private void warnMissing()
    {
        if (!this.warned)
        {
            Metamorph.log("ModelSquid '" + this.model.name + "' is missing the head limb; skipping head pitch.");
            this.warned = true;
        }
    }
}
