package mchorse.blockbuster_pack.client.render.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelLimb.ArmorSlot;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster_pack.client.model.ModelElytra;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class LayerElytra
{
    private static final ResourceLocation TEXTURE_ELYTRA = ResourceLocation.parse("textures/entity/elytra.png");

    private final ModelElytra modelElytra = new ModelElytra();

    public void doRenderLayer(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, ModelCustom model, float scale, boolean flying, boolean sneaking)
    {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);

        if (stack.getItem() != Items.ELYTRA || model.armor == null)
        {
            return;
        }

        for (ModelCustomRenderer renderer : model.armor)
        {
            ModelLimb limb = renderer.limb;

            if (limb.slot != ArmorSlot.CHEST)
            {
                continue;
            }

            matrices.pushPose();

            renderer.postRender(matrices, scale);
            applyElytraTransform(matrices, limb);

            this.modelElytra.setAngles(entity, flying, sneaking);

            VertexConsumer consumer = vertexConsumers.getBuffer(RenderType.armorCutoutNoCull(TEXTURE_ELYTRA));

            this.modelElytra.render(matrices, consumer, light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);

            if (stack.hasFoil())
            {
                VertexConsumer glint = vertexConsumers.getBuffer(RenderType.armorEntityGlint());

                this.modelElytra.render(matrices, glint, light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
            }

            matrices.popPose();
        }
    }

    public static void applyElytraTransform(PoseStack matrices, ModelLimb limb)
    {
        int w = limb.size[0];
        int h = limb.size[1];
        int d = limb.size[2];

        float ww = w / 8F;
        float hh = h / 8F;
        float dd = d / 8F;

        float offsetX = limb.anchor[0] * ww / 2;
        float offsetY = limb.anchor[1] * hh / 2;
        float offsetZ = limb.anchor[2] * dd / 2;

        matrices.translate(-ww / 4 + offsetX, hh / 4 - offsetY, dd / 4 - offsetZ);
        matrices.scale(w / 8F, h / 12F, d / 4F);
        matrices.translate(0.0F, -0.125F * 2.75F, 0.125F);
    }
}
