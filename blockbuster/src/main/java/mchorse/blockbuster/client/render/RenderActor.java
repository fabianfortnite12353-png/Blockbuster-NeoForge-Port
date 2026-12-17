package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.RenderingHandler;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster_pack.morphs.CustomMorph;
import mchorse.blockbuster_pack.trackers.ApertureCamera;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import mchorse.metamorph.api.morphs.AbstractMorph;

public class RenderActor extends LivingEntityRenderer<EntityActor, PlayerModel<EntityActor>>
{
    public static final ResourceLocation ACTOR_TEXTURE = ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, "textures/entity/actor.png");

    private static final double NAME_MAX_DISTANCE = 64;

    public RenderActor(EntityRendererProvider.Context context)
    {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityActor entity)
    {
        return ACTOR_TEXTURE;
    }

    @Override
    public boolean shouldRender(EntityActor entity, Frustum frustum, double x, double y, double z)
    {
        if (RenderingHandler.deferRenderLast(entity.renderLast, entity))
        {
            return false;
        }

        return shouldRender(Blockbuster.actorAlwaysRender.get(), super.shouldRender(entity, frustum, x, y, z));
    }

    public static boolean shouldRender(boolean actorAlwaysRender, boolean superShouldRender)
    {
        return actorAlwaysRender || superShouldRender;
    }

    @Override
    public void render(EntityActor entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light)
    {
        if (!ApertureCamera.capturing)
        {
            RenderingHandler.addRenderedEntity(entity);
        }

        this.shadowStrength = 0F;

        if (entity.invisible)
        {
            this.renderRecordingName(entity, matrices, vertexConsumers, light);

            return;
        }

        AbstractMorph morph = entity.getMorph();

        if (morph != null)
        {
            this.shadowStrength = 1.0F;
            this.shadowRadius = shadowSize(morph, entity);

            MorphRenderPipeline.drawEntity(morph, entity, matrices, vertexConsumers, light, tickDelta);
        }

        this.renderRecordingName(entity, matrices, vertexConsumers, light);

        if (entity.playback != null && entity.playback.record != null)
        {
            WorldDebugRenderer.addRecord(entity.playback.record);
        }
    }

    public static float shadowSize(AbstractMorph morph, EntityActor entity)
    {
        if (morph instanceof CustomMorph custom && custom.model != null)
        {
            return custom.getWidth(entity) * custom.model.scale[0];
        }

        return 0.5F;
    }

    private void renderRecordingName(EntityActor entity, PoseStack matrices, MultiBufferSource consumers, int light)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || !mc.getDebugOverlay().showDebugScreen() || this.entityRenderDispatcher.camera == null)
        {
            return;
        }

        if (entity.playback == null || entity.playback.record == null)
        {
            return;
        }

        if (this.entityRenderDispatcher.distanceToSqr(entity) > NAME_MAX_DISTANCE * NAME_MAX_DISTANCE)
        {
            return;
        }

        matrices.pushPose();

        matrices.translate(0, entity.getBbHeight() / 2F, 0);

        try
        {
            Nameplate.draw(matrices, consumers, entity.playback.record.filename,
                mc.font.lineHeight * Nameplate.SCALE / 2F, false, light);
        }
        finally
        {
            matrices.popPose();
        }
    }
}
