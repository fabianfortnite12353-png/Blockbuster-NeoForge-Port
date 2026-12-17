package mchorse.blockbuster_pack.client.render.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelLimb.ArmorSlot;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

public class LayerActorArmor
{
    private final HumanoidModel<LivingEntity> outer;
    private final HumanoidModel<LivingEntity> inner;

    public LayerActorArmor(HumanoidModel<LivingEntity> outer, HumanoidModel<LivingEntity> inner)
    {
        this.outer = outer;
        this.inner = inner;
    }

    public void doRenderLayer(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, ModelCustom model, float scale)
    {
        if (model.armor == null)
        {
            return;
        }

        for (ModelCustomRenderer limb : model.armor)
        {
            EquipmentSlot slot = limb.limb.slot.slot;

            if (slot == null)
            {
                continue;
            }

            ItemStack stack = entity.getItemBySlot(slot);

            if (stack.getItem() instanceof ArmorItem)
            {
                ArmorItem item = (ArmorItem) stack.getItem();

                if (item.getEquipmentSlot() == slot)
                {
                    this.renderArmorSlot(matrices, vertexConsumers, light, entity, stack, item, limb, scale);
                }
            }
        }
    }

    private void renderArmorSlot(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, ItemStack stack, ArmorItem item, ModelCustomRenderer limb, float scale)
    {
        HumanoidModel<LivingEntity> model = this.getModelForSlot(item.getEquipmentSlot());

        matrices.pushPose();

        limb.postRender(matrices, scale);

        ModelPart part = this.applyArmorLimb(matrices, model, limb.limb, limb.limb.slot);

        if (part != null)
        {
            boolean inner = limb.limb.slot.slot == EquipmentSlot.LEGS;

            /* 1.21: armor textures / dyeing come from the material's layers (leather: base + overlay) */
            for (ArmorMaterial.Layer layer : item.getMaterial().value().layers())
            {
                int color = -1;

                if (layer.dyeable())
                {
                    color = net.minecraft.util.FastColor.ARGB32.opaque(net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, -6265536));
                }

                ResourceLocation texture = layer.texture(inner);
                VertexConsumer consumer = vertexConsumers.getBuffer(RenderType.armorCutoutNoCull(texture));

                part.render(matrices, consumer, light, OverlayTexture.NO_OVERLAY, color);
            }

            if (stack.hasFoil())
            {
                VertexConsumer glint = vertexConsumers.getBuffer(RenderType.armorEntityGlint());

                part.render(matrices, glint, light, OverlayTexture.NO_OVERLAY, -1);
            }
        }

        matrices.popPose();
    }

    private HumanoidModel<LivingEntity> getModelForSlot(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.LEGS ? this.inner : this.outer;
    }

    public ModelPart applyArmorLimb(PoseStack matrices, HumanoidModel<LivingEntity> model, ModelLimb limb, ArmorSlot slot)
    {
        model.body.setPos(0, 0, 0);
        model.head.setPos(0, 0, 0);
        model.hat.setPos(0, 0, 0);
        model.leftArm.setPos(-0.1F, 0, 0);
        model.rightArm.setPos(0.1F, 0, 0);
        model.leftLeg.setPos(0, 0, 0);
        model.rightLeg.setPos(0, 0, 0);

        setVisible(model, false);

        ArmorPlacement placement = placeArmorSlot(matrices, limb, slot);

        if (placement == null)
        {
            return null;
        }

        ModelPart part = partFor(model, placement.part);

        part.visible = true;
        part.setPos(placement.pivotX, placement.pivotY, placement.pivotZ);

        return part;
    }

    public static ArmorPlacement placeArmorSlot(PoseStack matrices, ModelLimb limb, ArmorSlot slot)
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

        ArmorPlacement placement;

        switch (slot)
        {
            case HEAD:
                placement = new ArmorPlacement("head", w / 8F, h / 8F, d / 8F, 0, 4, 0);
                break;
            case CHEST:
                placement = new ArmorPlacement("body", w / 8F, h / 12F, d / 4F, 0, -6, 0);
                break;
            case LEFT_SHOULDER:
                placement = new ArmorPlacement("leftArm", w / 4F, h / 12F, d / 4F, -1, -4, 0);
                break;
            case RIGHT_SHOULDER:
                placement = new ArmorPlacement("rightArm", w / 4F, h / 12F, d / 4F, 1, -4, 0);
                break;
            case LEGGINGS:
                placement = new ArmorPlacement("body", w / 8F, h / 12F, d / 4F, 0, -6, 0);
                break;
            case LEFT_LEG:
            case LEFT_FOOT:
                placement = new ArmorPlacement("leftLeg", w / 4F, h / 12F, d / 4F, 0, -6, 0);
                break;
            case RIGHT_LEG:
            case RIGHT_FOOT:
                placement = new ArmorPlacement("rightLeg", w / 4F, h / 12F, d / 4F, 0, -6, 0);
                break;
            default:
                return null;
        }

        matrices.scale(placement.scaleX, placement.scaleY, placement.scaleZ);

        return placement;
    }

    private static ModelPart partFor(HumanoidModel<LivingEntity> model, String name)
    {
        switch (name)
        {
            case "head": return model.head;
            case "body": return model.body;
            case "leftArm": return model.leftArm;
            case "rightArm": return model.rightArm;
            case "leftLeg": return model.leftLeg;
            case "rightLeg": return model.rightLeg;
            default: return null;
        }
    }

    private static void setVisible(HumanoidModel<LivingEntity> model, boolean visible)
    {
        model.head.visible = visible;
        model.hat.visible = visible;
        model.body.visible = visible;
        model.leftArm.visible = visible;
        model.rightArm.visible = visible;
        model.leftLeg.visible = visible;
        model.rightLeg.visible = visible;
    }

    public ResourceLocation getArmorTexture(ArmorItem item, EquipmentSlot slot, String type)
    {
        boolean inner = slot == EquipmentSlot.LEGS;
        java.util.List<ArmorMaterial.Layer> layers = item.getMaterial().value().layers();
        int index = type == null ? 0 : 1;

        if (index >= layers.size())
        {
            index = 0;
        }

        return layers.get(index).texture(inner);
    }

    public static class ArmorPlacement
    {
        public final String part;
        public final float scaleX;
        public final float scaleY;
        public final float scaleZ;
        public final float pivotX;
        public final float pivotY;
        public final float pivotZ;

        public ArmorPlacement(String part, float scaleX, float scaleY, float scaleZ, float pivotX, float pivotY, float pivotZ)
        {
            this.part = part;
            this.scaleX = scaleX;
            this.scaleY = scaleY;
            this.scaleZ = scaleZ;
            this.pivotX = pivotX;
            this.pivotY = pivotY;
            this.pivotZ = pivotZ;
        }
    }
}
