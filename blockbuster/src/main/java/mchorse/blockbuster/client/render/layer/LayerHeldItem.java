package mchorse.blockbuster.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LayerHeldItem
{
    public void doRenderLayer(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, ModelCustom model, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale)
    {
        ItemStack mainHand = entity.getMainHandItem();
        ItemStack offHand = entity.getOffhandItem();

        if (mainHand.isEmpty() && offHand.isEmpty())
        {
            return;
        }

        HeldModel held = new HeldModel(model);

        held.limbSwing = limbSwing;
        held.limbSwingAmount = limbSwingAmount;
        held.ageInTicks = ageInTicks;
        held.netHeadYaw = netHeadYaw;
        held.headPitch = headPitch;
        held.scale = scale;

        renderHeldItem(matrices, vertexConsumers, light, entity, mainHand, held, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT);
        renderHeldItem(matrices, vertexConsumers, light, entity, offHand, held, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT);

        held.restore();
    }

    public static void renderHeldItem(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, ItemStack item, HeldModel model, ItemDisplayContext mode, HumanoidArm arm)
    {
        if (item.isEmpty())
        {
            return;
        }

        boolean leftHanded = arm == HumanoidArm.LEFT;

        for (ModelCustomRenderer limb : model.model.getRenderForArm(arm == HumanoidArm.LEFT))
        {
            model.setup();

            matrices.pushPose();
            applyTransform(matrices, limb);

            Minecraft mc = Minecraft.getInstance();

            mc.getItemRenderer().renderStatic(entity, item, mode, leftHanded, matrices, vertexConsumers, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());

            matrices.popPose();
        }
    }

    public static void applyTransform(PoseStack matrices, ModelCustomRenderer arm)
    {
        int[] size = arm.limb.size;
        float[] anchor = arm.limb.anchor;

        float x = (size[0] * (0.5F - anchor[0])) * 0.0625F;
        float y = size[1] * (size[1] * (1 - anchor[1]) / size[1]) * -0.0625F;
        float z = (size[2] * anchor[2]) * 0.0625F;

        boolean wide = size[0] > size[1];

        if (wide)
        {
            x = size[0] * (10.0F / 12.0F) * 0.0625F;
        }

        arm.postRender(matrices, 0.0625F);

        matrices.mulPose(Axis.XP.rotationDegrees(-90.0F));
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F));
        matrices.translate(x, z, y);

        if (wide)
        {
            matrices.mulPose(Axis.YP.rotationDegrees(-90.0F));
        }

        matrices.scale(arm.limb.itemScale, arm.limb.itemScale, arm.limb.itemScale);
    }

    public static class HeldModel
    {
        public float limbSwing;
        public float limbSwingAmount;
        public float ageInTicks;
        public float netHeadYaw;
        public float headPitch;
        public float scale;

        public ModelCustom model;
        public ModelPose pose;

        public HeldModel(ModelCustom model)
        {
            this.model = model;
            this.pose = model.pose;
        }

        public void setup()
        {
            this.model.pose = this.pose;
        }

        public void restore()
        {
            this.model.pose = this.pose;
        }
    }
}
