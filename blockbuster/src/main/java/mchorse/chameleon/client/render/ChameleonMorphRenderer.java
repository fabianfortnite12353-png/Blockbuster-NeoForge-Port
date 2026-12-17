package mchorse.chameleon.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.chameleon.lib.ChameleonAnimator;
import mchorse.chameleon.lib.ChameleonModel;
import mchorse.chameleon.lib.data.model.Model;
import mchorse.chameleon.lib.render.ChameleonRenderer;
import mchorse.chameleon.metamorph.ChameleonMorph;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.metamorph.bodypart.BodyPart;
import mchorse.metamorph.bodypart.BodyPartRenderer;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import mchorse.mclib.utils.Interpolations;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.mclib.client.render.RenderingUtilsClient;

public class ChameleonMorphRenderer implements IMorphRenderer<ChameleonMorph>
{
    private static final Vector3f GUI_LIGHT_0 = new Vector3f(0F, 0.85F, -1F).normalize();
    private static final Vector3f GUI_LIGHT_1 = new Vector3f(0F, 0.85F, 1F).normalize();

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(ChameleonMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        if (context == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        float scale = morph.getScale(partialTicks);
        PoseStack matrices = context.matrices;
        boolean captured = false;

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            captured = MatrixUtils.captureMatrix(
                RenderingUtilsClient.toVecmath(matrices.last().pose()));

            matrices.scale(scale, scale, scale);

            float bodyYaw = entity == null
                ? 0F
                : Interpolations.lerp(entity.yBodyRotO, entity.yBodyRot, partialTicks);

            matrices.mulPose(Axis.YP.rotationDegrees(-bodyYaw + 180));

            int overlay = entity == null
                ? OverlayTexture.NO_OVERLAY
                : LivingEntityRenderer.getOverlayCoords(entity, 0F);

            this.renderModel(morph, entity, partialTicks, matrices, context.consumers, context.light, overlay);
        }
        finally
        {
            if (captured)
            {
                MatrixUtils.releaseMatrix();
            }

            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Shared draw                                                           */
    /* --------------------------------------------------------------------- */

    private void renderModel(ChameleonMorph morph, LivingEntity target, float partialTicks, PoseStack matrices, MultiBufferSource consumers, int light, int overlay)
    {
        ChameleonModel chameleonModel = morph.getModel();

        if (chameleonModel == null)
        {
            return;
        }

        morph.checkAnimator();

        Model model = chameleonModel.model;

        ChameleonAnimator.resetPose(model);

        if (!chameleonModel.isStatic())
        {
            morph.getAnimator().applyActions(target, model, partialTicks);
        }

        morph.applyPose(model, partialTicks);

        /* Render the model */
        ResourceLocation texture = morph.skin == null ? null : morph.skin.toIdentifier();

        if (texture != null)
        {
            ChameleonRenderer.render(model, matrices,
                consumers.getBuffer(RenderType.entityTranslucent(texture)), light, overlay);
        }

        /* Render body parts */
        morph.parts.initBodyParts();

        for (BodyPart part : morph.parts.parts)
        {
            matrices.pushPose();

            try
            {
                if (ChameleonRenderer.postRender(model, part.limb, matrices))
                {
                    BodyPartRenderer.render(part, morph, target, partialTicks);
                }
            }
            finally
            {
                matrices.popPose();
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(ChameleonMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();

        if (dc == null)
        {
            return;
        }

        scale *= morph.scaleGui;

        PoseStack matrices = dc.pose();
        MultiBufferSource.BufferSource consumers = dc.bufferSource();

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, 0);
            matrices.scale(scale, scale, scale);
            matrices.mulPose(Axis.XN.rotationDegrees(45.0F));
            matrices.mulPose(Axis.YN.rotationDegrees(135.0F));
            matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));

            Matrix4f lightMatrix = new Matrix4f(matrices.last().normal());
            org.joml.Vector4f light0 = lightMatrix.transform(new org.joml.Vector4f(GUI_LIGHT_0, 1F));
            org.joml.Vector4f light1 = lightMatrix.transform(new org.joml.Vector4f(GUI_LIGHT_1, 1F));

            /* 1.21 no longer takes the matrix: the lights are pre-rotated here */
            RenderSystem.setupLevelDiffuseLighting(new Vector3f(light0.x, light0.y, light0.z), new Vector3f(light1.x, light1.y, light1.z));

            MorphRenderContext.push(matrices, consumers, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0F);

            try
            {
                this.renderModel(morph, player, 0F, matrices, consumers,
                    MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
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
}
