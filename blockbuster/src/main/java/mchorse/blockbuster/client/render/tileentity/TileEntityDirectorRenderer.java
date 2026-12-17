package mchorse.blockbuster.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.blockbuster.common.tileentity.TileEntityDirector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class TileEntityDirectorRenderer implements BlockEntityRenderer<TileEntityDirector>
{
    public TileEntityDirectorRenderer(BlockEntityRendererProvider.Context ctx)
    {}

    @Override
    public void render(TileEntityDirector entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || !mc.getDebugOverlay().showDebugScreen() || mc.options.hideGui)
        {
            return;
        }

        VertexConsumer buffer = vertexConsumers.getBuffer(RenderType.debugFilledBox());

        LevelRenderer.addChainedFilledBoxVertices(matrices, buffer, 0.25D, 0.25D, 0.25D, 0.75D, 0.75D, 0.75D, 1.0F, 0.0F, 0.0F, 0.5F);
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityDirector entity)
    {
        return true;
    }

    @Override
    public int getViewDistance()
    {
        return 256;
    }
}
