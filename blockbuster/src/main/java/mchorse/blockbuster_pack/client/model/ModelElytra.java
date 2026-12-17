package mchorse.blockbuster_pack.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ModelElytra
{
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public ModelElytra()
    {
        ModelPart root = ElytraModel.createLayer().bakeRoot();

        this.leftWing = root.getChild(PartNames.LEFT_WING);
        this.rightWing = root.getChild(PartNames.RIGHT_WING);
    }

    public static float[] targetAngles(boolean flying, boolean sneaking, Vec3 velocity)
    {
        float f = 0.2617994F;
        float f1 = -0.2617994F;
        float f2 = 0.0F;
        float f3 = 0.0F;

        if (flying)
        {
            float f4 = 1.0F;

            if (velocity.y < 0.0D)
            {
                Vec3 normalized = velocity.normalize();
                f4 = 1.0F - (float) Math.pow(-normalized.y, 1.5D);
            }

            f = f4 * 0.34906584F + (1.0F - f4) * f;
            f1 = f4 * -((float) Math.PI / 2F) + (1.0F - f4) * f1;
        }
        else if (sneaking)
        {
            f = ((float) Math.PI * 2F / 9F);
            f1 = -((float) Math.PI / 4F);
            f2 = 3.0F;
            f3 = 0.08726646F;
        }

        return new float[] {f, f1, f2, f3};
    }

    public void setAngles(LivingEntity entity, boolean flying, boolean sneaking)
    {
        float[] t = targetAngles(flying, sneaking, entity.getDeltaMovement());
        float f = t[0];
        float f1 = t[1];
        float f2 = t[2];
        float f3 = t[3];

        this.leftWing.x = 5.0F;
        this.leftWing.y = f2;

        if (entity instanceof IElytraAnimated)
        {
            IElytraAnimated actor = (IElytraAnimated) entity;

            actor.setRotateElytraX((float) (actor.getRotateElytraX() + (f - actor.getRotateElytraX()) * 0.1D));
            actor.setRotateElytraY((float) (actor.getRotateElytraY() + (f3 - actor.getRotateElytraY()) * 0.1D));
            actor.setRotateElytraZ((float) (actor.getRotateElytraZ() + (f1 - actor.getRotateElytraZ()) * 0.1D));

            this.leftWing.xRot = actor.getRotateElytraX();
            this.leftWing.yRot = actor.getRotateElytraY();
            this.leftWing.zRot = actor.getRotateElytraZ();
        }
        else
        {
            this.leftWing.xRot = f;
            this.leftWing.zRot = f1;
            this.leftWing.yRot = f3;
        }

        this.rightWing.x = -this.leftWing.x;
        this.rightWing.yRot = -this.leftWing.yRot;
        this.rightWing.y = this.leftWing.y;
        this.rightWing.xRot = this.leftWing.xRot;
        this.rightWing.zRot = -this.leftWing.zRot;
    }

    public void render(PoseStack matrices, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a)
    {
        int argb = net.minecraft.util.FastColor.ARGB32.colorFromFloat(a, r, g, b);

        this.leftWing.render(matrices, consumer, light, overlay, argb);
        this.rightWing.render(matrices, consumer, light, overlay, argb);
    }
}
