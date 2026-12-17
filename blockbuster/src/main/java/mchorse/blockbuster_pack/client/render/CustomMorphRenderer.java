package mchorse.blockbuster_pack.client.render;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.formats.obj.ShapeKey;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.client.render.IModelCustomMorph;
import mchorse.blockbuster.client.render.LayerBodyPart;
import mchorse.blockbuster.client.render.Nameplate;
import mchorse.blockbuster.client.render.PoseContexts;
import mchorse.blockbuster.client.render.RenderCustomActor;
import mchorse.blockbuster.client.render.RenderCustomModel;
import mchorse.blockbuster.client.textures.GifTexture;
import mchorse.blockbuster.common.OrientedBB;
import mchorse.blockbuster_pack.morphs.CustomMorph;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.render.McLibRenderLayers;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Map;

public class CustomMorphRenderer implements IMorphRenderer<CustomMorph>
{
    public static final RenderCustomModel RENDERER = new RenderCustomActor();

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(CustomMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        if (morph.model != null)
        {
            morph.fillObbs(false);
        }

        morph.updateModel();

        if (morph.model == null)
        {
            this.renderMissingModelName(morph, entity, x, y, z, context);

            return;
        }

        morph.parts.initBodyParts();

        ModelCustom model = this.setup(morph, entity, partialTicks);

        if (model == null)
        {
            return;
        }

        net.minecraft.resources.ResourceLocation texture = resolveTexture(morph, model.model);

        if (texture != null)
        {
            texture = GifTexture.resolveFrame(texture, entity.tickCount, partialTicks);
        }

        RenderCustomModel.bindLastTexture(resolveSkin(morph, model.model), texture);

        PoseStack matrices = context.matrices;
        MultiBufferSource consumers = context.consumers;

        if (matrices == null || consumers == null || texture == null)
        {
            return;
        }

        matrices.pushPose();
        matrices.translate(x, y, z);

        try
        {
            VertexConsumer consumer = consumers.getBuffer(McLibRenderLayers.model(texture, morph.keying));

            RENDERER.render(entity, partialTicks, RenderCustomModel.ApplyRotationsInput.of(entity, partialTicks),
                matrices, consumer, 1F, 1F, 1F, 1F, context.light, context.overlay);
        }
        finally
        {
            matrices.popPose();
        }
    }

    public static boolean shouldRenderMissingName(boolean debugHud)
    {
        return Blockbuster.modelBlockRenderMissingName.get() || debugHud;
    }

    private void renderMissingModelName(CustomMorph morph, LivingEntity entity, double x, double y, double z, MorphRenderContext context)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        if (!shouldRenderMissingName(mc.getDebugOverlay().showDebugScreen()))
        {
            return;
        }

        PoseStack matrices = context.matrices;

        matrices.pushPose();

        try
        {
            matrices.translate(x, y + 1D, z);

            RenderingUtilsClient.applyRevertRotationScale(matrices);

            Nameplate.draw(matrices, context.consumers, morph.getKey(), 0F,
                entity != null && entity.isShiftKeyDown(), context.light);
        }
        finally
        {
            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* First-person arm                                                      */
    /* --------------------------------------------------------------------- */

    @Override
    public boolean renderHand(CustomMorph morph, Player player, InteractionHand hand)
    {
        MorphRenderContext context = MorphRenderContext.current();

        if (context == null || context.matrices == null || context.consumers == null)
        {
            return false;
        }

        morph.updateModel();

        RENDERER.current = new MorphAdapter(morph);
        RENDERER.setupModel(player, context.partialTicks);

        if (RENDERER.mainModel == null)
        {
            return false;
        }

        net.minecraft.resources.ResourceLocation texture = resolveTexture(morph, RENDERER.mainModel.model);

        if (texture != null)
        {
            texture = GifTexture.resolveFrame(texture, player.tickCount, context.partialTicks);
        }

        RenderCustomModel.bindLastTexture(resolveSkin(morph, RENDERER.mainModel.model), texture);

        if (texture == null)
        {
            return true;
        }

        RENDERER.renderArm(player, hand == InteractionHand.OFF_HAND, context.matrices,
            context.consumers.getBuffer(RenderType.entityTranslucent(texture)),
            context.light, context.overlay);

        return true;
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(CustomMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        CustomMorph.setRenderingOnScreen(true);

        try
        {
            if (morph.model != null)
            {
                morph.fillObbs(false);
            }

            morph.updateModel();

            ModelCustom model = ModelCustom.MODELS.get(morph.getKey());

            if (model == null || morph.model == null)
            {
                this.drawMissingModel(morph, x, y);

                return;
            }

            Model data = model.model;

            if (data == null || (data.defaultTexture == null && !data.providesMtl && morph.skin == null))
            {
                return;
            }

            morph.parts.initBodyParts();

            float partialTicks = MorphRenderContext.current() == null ? 0F : MorphRenderContext.current().partialTicks;

            this.setup(morph, player, partialTicks);

            net.minecraft.resources.ResourceLocation texture = resolveTexture(morph, data);

            if (texture != null)
            {
                int ticks = player == null ? 0 : player.tickCount;

                texture = GifTexture.resolveFrame(texture, ticks, partialTicks);
            }

            RenderCustomModel.bindLastTexture(resolveSkin(morph, data), texture);

            this.drawModel(model, morph, player, x, y, scale * data.scaleGui * morph.scaleGui, alpha);
        }
        finally
        {
            CustomMorph.setRenderingOnScreen(false);
        }
    }

    private void drawModel(ModelCustom model, CustomMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();

        if (dc == null)
        {
            return;
        }

        net.minecraft.resources.ResourceLocation texture = RenderCustomModel.lastTexture;

        if (texture == null)
        {
            return;
        }

        PoseStack matrices = dc.pose();

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, 50.0F);
            matrices.last().pose().mul(new Matrix4f().scaling(-scale, scale, scale));
            matrices.mulPose(Axis.XN.rotationDegrees(45.0F));
            matrices.mulPose(Axis.YN.rotationDegrees(45.0F));
            matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));
            matrices.mulPose(Axis.YP.rotationDegrees(180.0F));

            matrices.last().pose().mul(new Matrix4f().scaling(-1.0F, -1.0F, 1.0F));
            matrices.translate(0.0F, -1.501F, 0.0F);

            PoseContext context = new PoseContext();

            context.ageInTicks = player == null ? 0 : player.tickCount;
            context.living = player != null;

            model.setRotationAngles(context);

            MultiBufferSource.BufferSource consumers = dc.bufferSource();

            MorphRenderContext.push(matrices, consumers, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0F);

            try
            {
                model.render(matrices, consumers.getBuffer(McLibRenderLayers.model(texture, morph.keying)),
                    1F, 1F, 1F, alpha, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

                LayerBodyPart.renderBodyParts(player, morph, morph.parts, model, context, 0F, RenderCustomModel.BODY_PART_SCALE);
            }
            finally
            {
                MorphRenderContext.pop();
            }

            consumers.endBatch();
        }
        finally
        {
            matrices.popPose();
        }
    }

    private void drawMissingModel(CustomMorph morph, int x, int y)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (dc == null || mc == null || mc.font == null)
        {
            return;
        }

        String error = I18n.get("blockbuster.morph_error");
        String name = morph.name == null ? "" : morph.name;
        int height = mc.font.lineHeight;

        dc.drawString(mc.font, error, x - mc.font.width(error) / 2, y - (int) (height * 2.5F), 0xff2222);
        dc.drawString(mc.font, name, x - mc.font.width(name) / 2, y - height, 0xffffff);

        /* Paint it here rather than at the end of the frame, or the next cell's
         * background covers it (GuiDraw.flush) */
        GuiDraw.flush();
    }

    /* --------------------------------------------------------------------- */
    /* Shared setup                                                          */
    /* --------------------------------------------------------------------- */

    private ModelCustom setup(CustomMorph morph, LivingEntity entity, float partialTicks)
    {
        RENDERER.current = new MorphAdapter(morph);
        RENDERER.setupModel(entity, partialTicks);

        ModelCustom model = RENDERER.mainModel;

        if (model == null)
        {
            return null;
        }

        PoseContext context = PoseContexts.fromEntity(entity, partialTicks);

        if (hasCape(model))
        {
            PoseContexts.applyCape(context, entity, partialTicks,
                morph.prevCapeX, morph.capeX, morph.prevCapeY, morph.capeY, morph.prevCapeZ, morph.capeZ);
        }

        model.setRotationAngles(context);

        /* Hand the pose input to the renderer so LayerBodyPart can re-apply it
         * after each body part (the nested morph render clobbers shared model
         * state). */
        RENDERER.poseContext = context;

        return model;
    }

    private static boolean hasCape(ModelCustom model)
    {
        if (model.limbs == null)
        {
            return false;
        }

        for (ModelCustomRenderer limb : model.limbs)
        {
            if (limb.limb != null && limb.limb.cape)
            {
                return true;
            }
        }

        return false;
    }

    private static net.minecraft.resources.ResourceLocation resolveTexture(CustomMorph morph, Model data)
    {
        ResourceLocation skin = resolveSkin(morph, data);

        return RenderCustomModel.skinOrBlank(skin == null ? null : skin.toIdentifier(), data);
    }

    private static ResourceLocation resolveSkin(CustomMorph morph, Model data)
    {
        return morph.skin != null ? morph.skin : (data == null ? null : data.defaultTexture);
    }

    public static class MorphAdapter implements IModelCustomMorph
    {
        public final CustomMorph morph;

        public MorphAdapter(CustomMorph morph)
        {
            this.morph = morph;
        }

        @Override
        public String getKey()
        {
            return this.morph.getKey();
        }

        @Override
        public ModelPose getPose(LivingEntity entity, float partialTicks)
        {
            return this.morph.getPose(entity, partialTicks);
        }

        @Override
        public Map<String, ResourceLocation> getMaterials()
        {
            return this.morph.materials;
        }

        @Override
        public List<ShapeKey> getShapesForRendering(float partialTicks)
        {
            return this.morph.getShapesForRendering(partialTicks);
        }

        @Override
        public float getScale()
        {
            return this.morph.scale;
        }

        @Override
        public boolean isKeying()
        {
            return this.morph.keying;
        }

        @Override
        public Map<ModelLimb, List<OrientedBB>> getOrientedBBs()
        {
            return this.morph.orientedBBlimbs;
        }

        @Override
        public AbstractMorph getMorph()
        {
            return this.morph;
        }
    }
}
