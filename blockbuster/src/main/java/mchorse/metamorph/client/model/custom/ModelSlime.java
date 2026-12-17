package mchorse.metamorph.client.model.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.parsing.IModelCustom;

public class ModelSlime extends ModelCustom implements IModelCustom
{
    public ModelCustomRenderer head;
    public ModelCustomRenderer right_eye;
    public ModelCustomRenderer left_eye;
    public ModelCustomRenderer mouth;
    public ModelCustomRenderer outer;

    public ModelSlime(Model model)
    {
        super(model);
    }

    @Override
    public void onGenerated()
    {}

    @Override
    public void render(PoseStack matrices, VertexConsumer consumer, float r, float g, float b, float a, int light, int overlay)
    {
        matrices.pushPose();
        matrices.translate(0.0F, -1.0F, 0.0F);

        if (this.head != null)
        {
            this.head.render(matrices, consumer, 0.0625F, r, g, b, a, light, overlay);
        }

        if (this.outer != null)
        {
            if (this.model.name.equals("Slime"))
            {
                this.outer.render(matrices, consumer, 0.0625F, r, g, b, a, light, overlay);
            }
            else
            {
                this.outer.render(matrices, consumer, 0.0625F, 1.0F, 1.0F, 1.0F, 0.8F, light, overlay);
            }
        }

        matrices.popPose();

        this.current = null;
    }
}
