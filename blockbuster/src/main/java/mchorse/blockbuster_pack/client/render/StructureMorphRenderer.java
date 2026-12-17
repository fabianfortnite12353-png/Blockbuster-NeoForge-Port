package mchorse.blockbuster_pack.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.blockbuster.client.render.ModelTransforms;
import mchorse.blockbuster_pack.morphs.StructureMorph;
import mchorse.blockbuster_pack.morphs.structure.StructureRenderer;
import mchorse.blockbuster_pack.morphs.structure.StructureRenderers;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import mchorse.vanilla_pack.render.VanillaPackMorphRenderers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class StructureMorphRenderer implements IMorphRenderer<StructureMorph>
{
    public static final float GUI_FIT = 0.65F;

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(StructureMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        StructureRenderer renderer = StructureRenderers.ensureLoaded(morph);

        if (renderer == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        PoseStack matrices = context.matrices;
        int light = VanillaPackMorphRenderers.lightOf(morph.lighting, context.light);

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            ModelTransforms.apply(matrices, pose(morph, partialTicks));
            matrices.translate(anchorX(morph, partialTicks), anchorY(morph, partialTicks), anchorZ(morph, partialTicks));

            renderer.render(matrices, context.consumers, morph, light, context.overlay);
            renderer.renderTEs(matrices, context.consumers, morph, partialTicks, light, context.overlay);
        }
        finally
        {
            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(StructureMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        StructureRenderer renderer = StructureRenderers.ensureLoaded(morph);
        GuiGraphics dc = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (renderer == null || dc == null || mc == null || renderer.size == null)
        {
            return;
        }

        float fit = scale / (GUI_FIT * largestDimension(renderer));

        PoseStack matrices = dc.pose();
        MultiBufferSource.BufferSource consumers = dc.bufferSource();

        matrices.pushPose();

        try
        {
            float lift = fit * 0.25F * (renderer.size.getX() + renderer.size.getZ()) + 1.0F;

            matrices.translate(x, y, lift);
            matrices.scale(-fit, -fit, -fit);
            matrices.mulPose(Axis.XN.rotationDegrees(45.0F));
            matrices.mulPose(Axis.YP.rotationDegrees(45.0F));

            renderer.render(matrices, consumers, morph, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            renderer.renderTEs(matrices, consumers, morph, mc.getTimer().getGameTimeDeltaPartialTick(false), MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            consumers.endBatch();
        }
        finally
        {
            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static int largestDimension(StructureRenderer renderer)
    {
        return Math.max(renderer.size.getX(), Math.max(renderer.size.getY(), renderer.size.getZ()));
    }

    public static ModelTransform pose(StructureMorph morph, float partialTicks)
    {
        if (!morph.animation.isInProgress())
        {
            return morph.pose;
        }

        ModelTransform transform = new ModelTransform();

        transform.copy(morph.pose);
        morph.animation.apply(transform, partialTicks);

        return transform;
    }

    public static float anchorX(StructureMorph morph, float partialTicks)
    {
        return anchor(morph, morph.animation.lastAnchorX, morph.anchorX, partialTicks);
    }

    public static float anchorY(StructureMorph morph, float partialTicks)
    {
        return anchor(morph, morph.animation.lastAnchorY, morph.anchorY, partialTicks);
    }

    public static float anchorZ(StructureMorph morph, float partialTicks)
    {
        return anchor(morph, morph.animation.lastAnchorZ, morph.anchorZ, partialTicks);
    }

    private static float anchor(StructureMorph morph, Float last, float target, float partialTicks)
    {
        if (!morph.animation.isInProgress() || last == null)
        {
            return target;
        }

        return morph.animation.interp.interpolate(last, target, morph.animation.getFactor(partialTicks));
    }
}
