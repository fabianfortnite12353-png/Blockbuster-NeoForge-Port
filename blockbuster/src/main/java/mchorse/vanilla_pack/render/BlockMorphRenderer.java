package mchorse.vanilla_pack.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import mchorse.vanilla_pack.morphs.BlockMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class BlockMorphRenderer implements IMorphRenderer<BlockMorph>
{
    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static void applyWorldTransform(PoseStack matrices, double x, double y, double z)
    {
        matrices.translate(x, y + 0.5F, z);
        matrices.mulPose(Axis.YP.rotationDegrees(-90.0F));
        matrices.translate(-0.5F, -0.5F, 0.5F);
        RenderingUtilsClient.blockBrightnessQuarterTurn(matrices);
    }

    public static void applyScreenTransform(PoseStack matrices, int x, int y, float scale)
    {
        matrices.translate(x, y, 0);
        matrices.scale(-scale, -scale, -scale);
        matrices.mulPose(Axis.XN.rotationDegrees(45.0F));
        matrices.mulPose(Axis.YP.rotationDegrees(45.0F));
        matrices.translate(0, 1, 0);
        RenderingUtilsClient.blockBrightnessQuarterTurn(matrices);
    }

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(BlockMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || morph.block == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        BlockRenderDispatcher blocks = mc.getBlockRenderer();

        if (blocks == null)
        {
            return;
        }

        PoseStack matrices = context.matrices;

        matrices.pushPose();

        try
        {
            applyWorldTransform(matrices, x, y, z);

            blocks.renderSingleBlock(morph.block, matrices, context.consumers,
                VanillaPackMorphRenderers.lightOf(morph.lighting, context.light), OverlayTexture.NO_OVERLAY);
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
    public void renderOnScreen(BlockMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (dc == null || mc == null || morph.block == null)
        {
            return;
        }

        BlockRenderDispatcher blocks = mc.getBlockRenderer();

        if (blocks == null)
        {
            return;
        }

        PoseStack matrices = dc.pose();
        MultiBufferSource.BufferSource consumers = dc.bufferSource();

        matrices.pushPose();

        try
        {
            applyScreenTransform(matrices, x, y, scale);

            blocks.renderSingleBlock(morph.block, matrices, consumers,
                MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            consumers.endBatch();
        }
        finally
        {
            matrices.popPose();
        }
    }
}
