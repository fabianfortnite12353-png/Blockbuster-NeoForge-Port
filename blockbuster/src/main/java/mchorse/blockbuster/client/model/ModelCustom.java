package mchorse.blockbuster.client.model;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelLimb.Holding;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.blockbuster.api.formats.obj.ShapeKey;
import mchorse.blockbuster.client.render.IModelCustomMorph;
import mchorse.blockbuster.common.OrientedBB;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.UseAnim;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

public class ModelCustom
{
    public static final Map<String, ModelCustom> MODELS = new HashMap<String, ModelCustom>();

    public Model model;
    public ModelPose pose;

    public Object current;

    private static boolean keyingFrame;

    public ModelCustomRenderer[] limbs;
    public ModelCustomRenderer[] renderable;

    public ModelCustomRenderer[] left;
    public ModelCustomRenderer[] right;
    public ModelCustomRenderer[] armor;

    public Map<String, ResourceLocation> materials;
    public List<ShapeKey> shapes;

    public ArmPose rightArmPose = ArmPose.EMPTY;
    public ArmPose leftArmPose = ArmPose.EMPTY;

    public ModelCustom(Model model)
    {
        this.model = model;
    }

    /**
     * Look up a limb renderer by limb name.
     */
    public ModelCustomRenderer get(String name)
    {
        for (ModelCustomRenderer renderer : this.limbs)
        {
            if (renderer.limb.name.equals(name))
            {
                return renderer;
            }
        }

        return null;
    }

    public boolean isKeying()
    {
        return this.current instanceof IModelCustomMorph && ((IModelCustomMorph) this.current).isKeying();
    }

    public Map<ModelLimb, List<OrientedBB>> getOrientedBBs()
    {
        return this.current instanceof IModelCustomMorph ? ((IModelCustomMorph) this.current).getOrientedBBs() : null;
    }

    public void updateObbCenters(double x, double y, double z)
    {
        Map<ModelLimb, List<OrientedBB>> obbs = this.getOrientedBBs();

        if (obbs == null)
        {
            return;
        }

        for (List<OrientedBB> list : obbs.values())
        {
            if (list == null)
            {
                continue;
            }

            for (OrientedBB obb : list)
            {
                obb.center.set(x, y, z);
            }
        }
    }

    public static boolean isKeyingFrame()
    {
        return keyingFrame;
    }

    public void render(PoseStack matrices, VertexConsumer consumer, float r, float g, float b, float a, int light, int overlay)
    {
        boolean previous = keyingFrame;

        keyingFrame = this.isKeying();

        try
        {
            for (ModelCustomRenderer limb : this.renderable)
            {
                limb.render(matrices, consumer, 0.0625F, r, g, b, a, light, overlay);
            }
        }
        finally
        {
            keyingFrame = previous;
            this.current = null;
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public void setHands(PoseContext context)
    {
        if (!context.living)
        {
            this.leftArmPose = ArmPose.EMPTY;
            this.rightArmPose = ArmPose.EMPTY;

            return;
        }

        ArmPose right = ArmPose.EMPTY;
        ArmPose left = ArmPose.EMPTY;

        if (context.rightItemPresent)
        {
            right = ArmPose.ITEM;

            if (context.itemInUseCount > 0)
            {
                if (context.rightUseAction == UseAnim.BLOCK)
                {
                    right = ArmPose.BLOCK;
                }
                else if (context.rightUseAction == UseAnim.BOW)
                {
                    right = ArmPose.BOW_AND_ARROW;
                }
            }

            if (context.rightItemIsGun)
            {
                if (context.gunAlwaysArmsShootingPose)
                {
                    right = ArmPose.BOW_AND_ARROW;
                }
                else if (context.gunEnableArmsShootingPose && context.gunShoot.getAsBoolean())
                {
                    right = ArmPose.BOW_AND_ARROW;
                }
            }
        }

        if (context.leftItemPresent)
        {
            left = ArmPose.ITEM;

            if (context.itemInUseCount > 0 && context.leftUseAction == UseAnim.BLOCK)
            {
                left = ArmPose.BLOCK;
            }
        }

        this.rightArmPose = right;
        this.leftArmPose = left;
    }

    public void setRotationAngles(PoseContext context)
    {
        this.setHands(context);

        float PI = (float) Math.PI;

        for (ModelCustomRenderer limb : this.limbs)
        {
            boolean mirror = limb.limb.mirror;
            boolean invert = limb.limb.invert;

            if (limb instanceof ModelOBJRenderer)
            {
                ModelOBJRenderer obj = (ModelOBJRenderer) limb;

                obj.materials = this.materials;
                obj.shapes = this.shapes;
            }

            float factor = mirror ^ invert ? -1 : 1;

            /* Snapshot the static pose angles (and the pose-freeze factor). */
            float anim = this.applyLimbPose(limb);
            float rotateX = limb.rotateAngleX;
            float rotateY = limb.rotateAngleY;
            float rotateZ = limb.rotateAngleZ;

            if (limb.limb.cape && context.capeActive)
            {
                double dX = context.capeDX;
                double dY = context.capeDY;
                double dZ = context.capeDZ;
                float bodyYaw = context.bodyYaw;
                double sin = Mth.sin(bodyYaw / 180 * PI);
                double cos = -Mth.cos(bodyYaw / 180 * PI);
                float h = (float) Mth.clamp(dY * 10.0F, -6.0F, 32.0F);
                float pitch = (float) (dX * sin + dZ * cos) * 100.0F;
                float yaw = (float) (dX * cos - dZ * sin) * 100.0F;

                if (pitch > 0.0F)
                {
                    pitch = -pitch;
                }

                h += Mth.sin(context.distanceWalked * 6.0F) * 32.0F * context.cameraYaw;

                limb.rotateAngleX += (6.0F + pitch / 2.0F + h) / 180 * PI;
                limb.rotateAngleY += (yaw / 2.0F * 0) / 180 * PI;
            }

            if ((limb.limb.lookX || limb.limb.lookY) && !limb.limb.wheel)
            {
                if (limb.limb.lookX)
                {
                    limb.rotateAngleX += context.headPitch * 0.017453292F;
                }

                if (limb.limb.lookY)
                {
                    if (invert)
                    {
                        limb.rotateAngleZ += context.netHeadYaw * 0.017453292F;
                    }
                    else
                    {
                        limb.rotateAngleY += context.netHeadYaw * 0.017453292F;
                    }
                }
            }

            if (limb.limb.swinging)
            {
                boolean flag = context.living && context.ticksElytraFlying > 4;
                float f = 1.0F;

                if (flag)
                {
                    f = (float) (context.motionX * context.motionX + context.motionY * context.motionY + context.motionZ * context.motionZ);
                    f = f / 0.2F;
                    f = f * f * f;
                }

                if (f < 1.0F)
                {
                    f = 1.0F;
                }

                float f2 = mirror ^ invert ? 1 : 0;
                float f3 = limb.limb.holding == Holding.NONE ? 1.4F : 1.0F;

                limb.rotateAngleX += Mth.cos(context.limbSwing * 0.6662F + PI * f2) * f3 * context.limbSwingAmount / f;
            }

            if (limb.limb.idle)
            {
                limb.rotateAngleZ += (Mth.cos(context.ageInTicks * 0.09F) * 0.05F + 0.05F) * factor;
                limb.rotateAngleX += (Mth.sin(context.ageInTicks * 0.067F) * 0.05F) * factor;
            }

            if (limb.limb.swiping && !limb.limb.wing && context.swingProgress > 0.0F)
            {
                float swing = context.swingProgress;
                float bodyY = Mth.sin(Mth.sqrt(swing) * PI * 2F) * 0.2F;

                swing = 1.0F - swing;
                swing = swing * swing * swing;
                swing = 1.0F - swing;

                float sinSwing = Mth.sin(swing * PI);
                float sinSwing2 = Mth.sin(context.swingProgress * PI) * -(0.0F - 0.7F) * 0.75F;

                limb.rotateAngleX = limb.rotateAngleX - (sinSwing * 1.2F + sinSwing2);
                limb.rotateAngleY += bodyY * 2.0F * factor;
                limb.rotateAngleZ += Mth.sin(context.swingProgress * PI) * -0.4F * factor;
            }

            if (limb.limb.holding != Holding.NONE)
            {
                boolean right = limb.limb.holding == Holding.RIGHT;
                ArmPose pose = right ? this.rightArmPose : this.leftArmPose;
                ArmPose opposite = right ? this.leftArmPose : this.rightArmPose;

                switch (pose)
                {
                    case BLOCK:
                        limb.rotateAngleX = limb.rotateAngleX * 0.5F - 0.9424779F;
                        limb.rotateAngleY = 0.5235988F * (right ? -1 : 1);
                        break;

                    case ITEM:
                        if (limb.limb.hold)
                        {
                            limb.rotateAngleX = limb.rotateAngleX * 0.5F - PI / 10F;
                        }
                        break;

                    default:
                        break;
                }

                float rotateAngleX = context.headPitch * 0.017453292F;
                float rotateAngleY = context.netHeadYaw * 0.017453292F;

                if (right && pose == ArmPose.BOW_AND_ARROW)
                {
                    limb.rotateAngleY = -0.1F + rotateAngleY - 0.4F;
                    limb.rotateAngleY = 0.1F + rotateAngleY;
                    limb.rotateAngleX = -(PI / 2F) + rotateAngleX;
                    limb.rotateAngleX = -(PI / 2F) + rotateAngleX;
                }
                else if (!right && opposite == ArmPose.BOW_AND_ARROW)
                {
                    limb.rotateAngleY = -0.1F + rotateAngleY;
                    limb.rotateAngleY = 0.1F + rotateAngleY + 0.4F;
                    limb.rotateAngleX = -(PI / 2F) + rotateAngleX;
                    limb.rotateAngleX = -(PI / 2F) + rotateAngleX;
                }
            }

            if (limb.limb.wheel)
            {
                limb.rotateAngleX += context.limbSwing * factor;

                if (limb.limb.lookY)
                {
                    limb.rotateAngleY = context.netHeadYaw / 180 * PI;
                }
            }

            if (limb.limb.wing)
            {
                float wingFactor = Mth.cos(context.ageInTicks * 1.3F) * PI * 0.25F * (0.5F + context.limbSwingAmount) * factor;

                if (limb.limb.swiping)
                {
                    limb.rotateAngleZ = wingFactor;
                }
                else
                {
                    limb.rotateAngleY = wingFactor;
                }
            }

            if (limb.limb.roll)
            {
                limb.rotateAngleZ += -context.roll / 180F * PI;
            }

            limb.rotateAngleX = (limb.rotateAngleX - rotateX) * anim + rotateX;
            limb.rotateAngleY = (limb.rotateAngleY - rotateY) * anim + rotateY;
            limb.rotateAngleZ = (limb.rotateAngleZ - rotateZ) * anim + rotateZ;
        }
    }

    public void renderForStencil(PoseStack matrices, ModelCustomRenderer.StencilConsumers buffers, int light, int overlay)
    {
        for (int i = 0; i < this.limbs.length; i++)
        {
            this.limbs[i].setupStencilRendering(i + 1);
        }

        try
        {
            for (ModelCustomRenderer limb : this.renderable)
            {
                limb.renderForStencil(matrices, buffers, 0.0625F, light, overlay);
            }
        }
        finally
        {
            for (ModelCustomRenderer limb : this.limbs)
            {
                limb.stencilRendering = false;
            }
        }
    }

    public String getStencilLimbName(int value)
    {
        int index = value - 1;

        if (this.limbs == null || index < 0 || index >= this.limbs.length)
        {
            return null;
        }

        return this.limbs[index].limb.name;
    }

    public float applyLimbPose(ModelCustomRenderer limb)
    {
        ModelTransform trans = this.pose.limbs.get(limb.limb.name);
        ModelTransform resolved = trans == null ? ModelTransform.DEFAULT : trans;

        limb.applyTransform(resolved);

        return 1F - resolved.getFixed();
    }

    public ModelCustomRenderer[] getRenderForArm(boolean leftSide)
    {
        return leftSide ? this.left : this.right;
    }

    /**
     * Clean up resources used by this model.
     */
    public void delete()
    {
        for (ModelCustomRenderer renderer : this.limbs)
        {
            renderer.delete();
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static void removeModel(String key, Executor renderThread)
    {
        ModelCustom model = MODELS.remove(key);

        if (model != null)
        {
            renderThread.execute(model::delete);
        }
    }
}
