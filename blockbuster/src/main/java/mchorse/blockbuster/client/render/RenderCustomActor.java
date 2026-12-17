package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.client.render.layer.LayerHeldItem;
import mchorse.blockbuster_pack.client.render.layers.LayerActorArmor;
import mchorse.blockbuster_pack.client.render.layers.LayerCustomHead;
import mchorse.blockbuster_pack.client.render.layers.LayerElytra;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;

public class RenderCustomActor extends RenderCustomModel
{
    public static final String[] LAYER_ORDER =
    {
        "LayerElytra",
        "LayerBodyPart",
        "LayerActorArmor",
        "LayerCustomHead",
        "LayerHeldItem"
    };

    private Layers layers;

    public static boolean canRenderName(boolean hasCustomName, boolean guiEnabled, boolean isPointedEntity)
    {
        return hasCustomName && (Blockbuster.actorAlwaysRenderNames.get() || (guiEnabled && isPointedEntity));
    }

    @Override
    protected boolean canRenderName(boolean vanillaRule, boolean hasCustomName, boolean hudEnabled, boolean isPointedEntity)
    {
        return canRenderName(hasCustomName, hudEnabled, isPointedEntity);
    }

    @Override
    protected void renderLayers(LivingEntity entity, float partialTicks, PoseStack matrices)
    {
        ModelCustom model = this.mainModel;
        PoseContext pose = this.poseContext;
        MorphRenderContext frame = MorphRenderContext.current();
        Layers layers = this.layers();

        boolean drawable = entity != null && model != null && layers != null
            && frame != null && frame.consumers != null && matrices != null;

        if (drawable)
        {
            layers.elytra.doRenderLayer(matrices, frame.consumers, frame.light, entity, model,
                BODY_PART_SCALE, entity.isFallFlying(), entity.isCrouching());
        }

        super.renderLayers(entity, partialTicks, matrices);

        if (!drawable)
        {
            return;
        }

        /* super restored the renderer's fields, so re-read the model it points
         * at rather than trusting the local from before the body parts. */
        model = this.mainModel;

        if (model == null)
        {
            return;
        }

        float limbSwing = pose == null ? 0F : pose.limbSwing;
        float limbSwingAmount = pose == null ? 0F : pose.limbSwingAmount;
        float ageInTicks = pose == null ? 0F : pose.ageInTicks;
        float netHeadYaw = pose == null ? 0F : pose.netHeadYaw;
        float headPitch = pose == null ? 0F : pose.headPitch;

        layers.armor.doRenderLayer(matrices, frame.consumers, frame.light, entity, model, BODY_PART_SCALE);
        layers.head.doRenderLayer(matrices, frame.consumers, frame.light, entity, model, limbSwing, BODY_PART_SCALE);
        layers.heldItem.doRenderLayer(matrices, frame.consumers, frame.light, entity, model,
            limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, BODY_PART_SCALE);
    }

    private Layers layers()
    {
        if (this.layers != null)
        {
            return this.layers;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getEntityModels() == null)
        {
            return null;
        }

        try
        {
            EntityModelSet loader = mc.getEntityModels();

            this.layers = new Layers(
                new LayerElytra(),
                new LayerActorArmor(
                    new HumanoidModel<LivingEntity>(loader.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                    new HumanoidModel<LivingEntity>(loader.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR))),
                new LayerCustomHead(
                    new SkullModel(loader.bakeLayer(ModelLayers.PLAYER_HEAD)),
                    LayerCustomHead::resolveProfile),
                new LayerHeldItem());
        }
        catch (Exception e)
        {
            return null;
        }

        return this.layers;
    }

    /** The four instance layers, built together so the stack is all-or-nothing. */
    private static final class Layers
    {
        final LayerElytra elytra;
        final LayerActorArmor armor;
        final LayerCustomHead head;
        final LayerHeldItem heldItem;

        Layers(LayerElytra elytra, LayerActorArmor armor, LayerCustomHead head, LayerHeldItem heldItem)
        {
            this.elytra = elytra;
            this.armor = armor;
            this.head = head;
            this.heldItem = heldItem;
        }
    }
}
