package mchorse.metamorph.client.gui.creative;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;

public class GuiMorphRenderer extends GuiModelRenderer
{
    public AbstractMorph morph;

    public GuiMorphRenderer(Minecraft mc)
    {
        super(mc);
    }

    @Override
    protected void drawUserModel(GuiContext context)
    {
        if (this.morph == null || this.morph.errorRendering)
        {
            return;
        }

        renderInFrame(this.mc, this.morph, this.entity, 0, 0, 0, this.entity == null ? 0 : this.entity.yBodyRot, context.partialTicks);
    }

    public static boolean renderInFrame(Minecraft mc, AbstractMorph morph, LivingEntity entity, double x, double y, double z, float yaw, float partialTicks)
    {
        if (mc == null || morph == null || entity == null)
        {
            return false;
        }

        MultiBufferSource.BufferSource consumers = mc.renderBuffers().bufferSource();

        MorphRenderContext.push(new PoseStack(), consumers, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, partialTicks);

        try
        {
            return MorphRenderUtils.render(morph, entity, x, y, z, yaw, partialTicks);
        }
        finally
        {
            try
            {
                consumers.endBatch();
            }
            finally
            {
                MorphRenderContext.pop();
            }
        }
    }
}
