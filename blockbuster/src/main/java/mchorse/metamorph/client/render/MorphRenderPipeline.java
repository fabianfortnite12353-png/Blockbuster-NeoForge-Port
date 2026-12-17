package mchorse.metamorph.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.vanilla_pack.render.VanillaPackMorphRenderers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class MorphRenderPipeline
{
    private MorphRenderPipeline()
    {}

    public static void install()
    {
        MorphRendererRegistry.register(EntityMorph.class, new EntityMorphRenderer());
        VanillaPackMorphRenderers.register();
        MorphRendererRegistry.install();

        MorphRenderer.provider = MorphRenderPipeline::stateOf;
        MorphRenderer.drawer = MorphRenderPipeline::draw;
    }

    public static MorphRenderer.MorphState stateOf(Player player)
    {
        IMorphing morphing = Morphing.get(player);

        if (morphing == null)
        {
            return null;
        }

        return new MorphRenderer.MorphState(morphing.getCurrentMorph(), morphing.getPreviousMorph(), morphing.getAnimation());
    }

    public static boolean draw(AbstractMorph morph, Player player, PoseStack matrices, MultiBufferSource consumers, int light, float tickDelta)
    {
        return drawEntity(morph, player, matrices, consumers, light, tickDelta);
    }

    public static boolean canDraw(AbstractMorph morph)
    {
        return morph != null && MorphRendererRegistry.get(morph) != null;
    }

    public static boolean drawEntity(AbstractMorph morph, LivingEntity entity, PoseStack matrices, MultiBufferSource consumers, int light, float tickDelta)
    {
        if (!canDraw(morph) || entity == null)
        {
            return false;
        }

        float yaw = Mth.rotLerp(tickDelta, entity.yBodyRotO, entity.yBodyRot);

        MorphRenderContext.push(matrices, consumers, light,
            LivingEntityRenderer.getOverlayCoords(entity, 0F), tickDelta);

        try
        {
            return MorphRenderUtils.render(morph, entity, 0, 0, 0, yaw, tickDelta);
        }
        finally
        {
            MorphRenderContext.pop();
        }
    }
}
