package mchorse.blockbuster.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.function.Function;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.RenderingHandler;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.common.tileentity.TileEntityModelSettings;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;

public class TileEntityModelRenderer implements BlockEntityRenderer<TileEntityModel>
{
    public static MorphDrawer morphDrawer;

    public static Function<LivingEntity, AbstractMorph> entityMorphOverride;

    public static ShadowDrawer shadowRenderer;

    public RenderShadow renderer;

    public TileEntityModelRenderer(BlockEntityRendererProvider.Context context)
    {}

    @Override
    public void render(TileEntityModel te, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay)
    {
        Minecraft mc = Minecraft.getInstance();
        TileEntityModelSettings settings = te.getSettings();

        boolean deferred = RenderingHandler.deferRenderLast(settings.isRenderLast(), te);

        if (ModelBlockRenderGate.shouldRender(te.morph.isEmpty(), Blockbuster.modelBlockDisableRendering.get(), settings.isRenderAlways(), settings.isEnabled(), deferred))
        {
            AbstractMorph morph = te.morph.get();

            if (this.renderer == null)
            {
                this.renderer = new RenderShadow();
            }

            if (te.entity == null)
            {
                te.createEntity(mc.level);
            }

            if (te.entity != null)
            {
                LivingEntity entity = te.entity;

                AbstractMorph override = entityMorphOverride == null ? null : entityMorphOverride.apply(entity);

                if (override != null)
                {
                    morph = override;
                }

                BlockPos pos = te.getBlockPos();

                entity.moveTo(pos.getX() + ModelBlockTransform.offsetX(settings), pos.getY() + ModelBlockTransform.offsetY(settings), pos.getZ() + ModelBlockTransform.offsetZ(settings), 0, 0);
                entity.yHeadRot = entity.yHeadRotO = settings.getRotateYawHead();
                entity.setYRot(0);
                entity.yRotO = 0;
                entity.setXRot(settings.getRotatePitch());
                entity.xRotO = settings.getRotatePitch();
                entity.yBodyRot = entity.yBodyRotO = settings.getRotateBody();
                entity.setDeltaMovement(0, 0, 0);

                float xx = ModelBlockTransform.offsetX(settings);
                float yy = ModelBlockTransform.offsetY(settings);
                float zz = ModelBlockTransform.offsetZ(settings);

                matrices.pushPose();

                try
                {
                    ModelBlockTransform.place(matrices, settings);
                    ModelBlockTransform.apply(matrices, settings);

                    if (morphDrawer != null)
                    {
                        morphDrawer.draw(morph, entity, matrices, vertexConsumers, light, overlay, tickDelta);
                    }
                }
                finally
                {
                    matrices.popPose();
                }

                if (settings.isShadow() && shadowRenderer != null)
                {
                    this.renderer.setShadowSize(morph.getWidth(entity) * 0.8F);
                    shadowRenderer.draw(entity, matrices, vertexConsumers, xx, yy, zz, this.renderer.shadowSize, this.renderer.shadowOpaque, tickDelta);
                }
            }
        }

        if (!deferred && mc.getDebugOverlay().showDebugScreen() && (!mc.options.hideGui || Blockbuster.modelBlockRenderDebuginf1.get()))
        {
            this.renderDebug(te, settings, matrices, vertexConsumers);
        }
    }

    private void renderDebug(TileEntityModel te, TileEntityModelSettings settings, PoseStack matrices, MultiBufferSource vertexConsumers)
    {
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderType.lines());

        boolean error = !te.morph.isEmpty() && te.morph.get().errorRendering;
        float[] color = ModelBlockDebug.statusColor(settings.isEnabled(), error);

        float x = settings.getX();
        float y = settings.getY();
        float z = settings.getZ();

        /* Status cube around the block centre (block corner origin). */
        LevelRenderer.renderLineBox(matrices, buffer, 0.25F, 0.25F, 0.25F, 0.75F, 0.75F, 0.75F, color[0], color[1], color[2], 0.35F);

        /* White marker cube at the settings offset. */
        LevelRenderer.renderLineBox(matrices, buffer, 0.45F + x, y, 0.45F + z, 0.55F + x, 0.1F + y, 0.55F + z, 1, 1, 1, 0.85F);

        if (ModelBlockDebug.shouldDrawBeam(x, y, z))
        {
            LevelRenderer.renderLineBox(matrices, buffer, 0.45F, 0, 0.45F, 0.55F, 0.1F, 0.55F, 1, 1, 1, 0.85F);

            double distance = ModelBlockDebug.distance(x, y, z);
            double yaw = ModelBlockDebug.beamYaw(x, z);
            double pitch = ModelBlockDebug.beamPitch(x, y, z);

            matrices.pushPose();
            matrices.translate(0.5, 0.05F, 0.5);
            matrices.mulPose(Axis.YP.rotationDegrees((float) yaw));
            matrices.mulPose(Axis.XP.rotationDegrees((float) pitch));

            LevelRenderer.renderLineBox(matrices, buffer, -0.025F, -0.025F, 0, 0.025F, 0.025F, -distance, 0, 0, 0, 0.5F);

            matrices.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityModel te)
    {
        return te.getSettings().isGlobal();
    }

    public interface MorphDrawer
    {
        void draw(AbstractMorph morph, LivingEntity entity, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay, float tickDelta);
    }

    public interface ShadowDrawer
    {
        void draw(LivingEntity entity, PoseStack matrices, MultiBufferSource vertexConsumers, double x, double y, double z, float shadowSize, float shadowOpacity, float tickDelta);
    }

    public static class RenderShadow
    {
        public float shadowSize;
        public float shadowOpaque = 0.8F;

        public void setShadowSize(float size)
        {
            this.shadowSize = size;
            this.shadowOpaque = 0.8F;
        }
    }
}
