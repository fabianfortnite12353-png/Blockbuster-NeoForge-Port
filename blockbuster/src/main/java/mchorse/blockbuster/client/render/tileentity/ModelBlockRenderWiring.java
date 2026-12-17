package mchorse.blockbuster.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;

public final class ModelBlockRenderWiring
{
    private ModelBlockRenderWiring()
    {}

    public static void install()
    {
        TileEntityModelRenderer.morphDrawer = ModelBlockRenderWiring::drawMorph;

        TileEntityModelRenderer.entityMorphOverride = EntityUtils::getMorph;

        TileEntityModelRenderer.shadowRenderer = ModelBlockShadow::draw;

        TileEntityModelItemStackRenderer.liveDrawer = TileEntityModelItemStackRenderer::drawLive;
        TileEntityModelItemStackRenderer.staticDrawer = ModelBlockStaticItemModel::draw;

        ModelBlockStaticItemModel.register();
    }

    public static void drawMorph(AbstractMorph morph, LivingEntity entity, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay, float tickDelta)
    {
        if (morph == null)
        {
            return;
        }

        MorphRenderContext.push(matrices, vertexConsumers, light, overlay, tickDelta);

        try
        {
            MorphRenderUtils.render(morph, entity, 0, 0, 0, 0, tickDelta);
        }
        finally
        {
            MorphRenderContext.pop();
        }
    }
}
