package mchorse.chameleon.metamorph.editor;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import mchorse.chameleon.lib.ChameleonModel;
import mchorse.chameleon.lib.render.ChameleonRenderer;
import mchorse.chameleon.lib.utils.MatrixStack;
import mchorse.chameleon.metamorph.ChameleonMorph;
import mchorse.chameleon.metamorph.editor.render.ChameleonHighlightRenderer;
import mchorse.chameleon.metamorph.editor.render.ChameleonStencilRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.metamorph.client.gui.creative.GuiMorphRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

public class GuiChameleonModelRenderer extends GuiMorphRenderer
{
    private static final MatrixStack MATRIX_STACK = new MatrixStack();
    private static final ChameleonStencilRenderer STENCIL_RENDERER = new ChameleonStencilRenderer();
    private static final ChameleonHighlightRenderer HIGHLIGHT_RENDERER = new ChameleonHighlightRenderer();

    /** A 1x1 white texture, so the stencil pass always has a cutout layer. */
    private static final ResourceLocation BLANK = ResourceLocation.fromNamespaceAndPath("mclib", "textures/pixel.png");

    public String boneName = "";

    public GuiChameleonModelRenderer(Minecraft mc)
    {
        super(mc);
    }

    @Override
    protected void drawUserModel(GuiContext context)
    {
        super.drawUserModel(context);
        this.drawHighlight(context);
        this.tryPicking(context);
    }

    private void drawHighlight(GuiContext context)
    {
        if (!(this.morph instanceof ChameleonMorph))
        {
            return;
        }

        ChameleonModel model = ((ChameleonMorph) this.morph).getModel();

        if (model == null || this.boneName.isEmpty())
        {
            return;
        }

        float scale = ((ChameleonMorph) this.morph).scale;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        com.mojang.blaze3d.vertex.PoseStack matrices = new com.mojang.blaze3d.vertex.PoseStack();

        matrices.pushPose();

        try
        {
            matrices.mulPose(Axis.YP.rotationDegrees(180 - (this.customEntity ? this.entityYawBody : 0)));
            matrices.scale(scale, scale, scale);

            HIGHLIGHT_RENDERER.setBoneName(this.boneName);
            HIGHLIGHT_RENDERER.setMatrices(matrices);

            ChameleonRenderer.processRenderModel(HIGHLIGHT_RENDERER, null, MATRIX_STACK, model.model);
        }
        finally
        {
            matrices.popPose();

            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    @Override
    protected void drawForStencil(GuiContext context)
    {
        if (!(this.morph instanceof ChameleonMorph) || this.mc == null)
        {
            return;
        }

        ChameleonMorph morph = (ChameleonMorph) this.morph;
        ChameleonModel model = morph.getModel();

        if (model == null)
        {
            return;
        }

        float scale = morph.scale;
        ResourceLocation texture = morph.skin == null ? BLANK : morph.skin.toIdentifier();

        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();

        com.mojang.blaze3d.vertex.PoseStack matrices = new com.mojang.blaze3d.vertex.PoseStack();

        matrices.pushPose();

        try
        {
            matrices.mulPose(Axis.YP.rotationDegrees(180 - (this.customEntity ? this.entityYawBody : 0)));
            matrices.scale(scale, scale, scale);

            MultiBufferSource.BufferSource immediate = this.mc.renderBuffers().bufferSource();
            RenderType layer = RenderType.entityCutoutNoCull(texture);

            STENCIL_RENDERER.setBones(model.getBoneNames());
            STENCIL_RENDERER.setup(() ->
            {
                immediate.endBatch();

                return immediate.getBuffer(layer);
            }, matrices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            ChameleonRenderer.processRenderModel(STENCIL_RENDERER, null, MATRIX_STACK, model.model);

            immediate.endBatch();
        }
        catch (Exception e)
        {
        }
        finally
        {
            matrices.popPose();

            RenderSystem.enableCull();
        }
    }

    @Override
    protected String getStencilValue(int value)
    {
        if (value == 0)
        {
            return null;
        }

        value -= 1;

        if (this.morph instanceof ChameleonMorph)
        {
            ChameleonMorph morph = (ChameleonMorph) this.morph;
            ChameleonModel model = morph.getModel();

            if (model != null)
            {
                List<String> bones = model.getBoneNames();

                if (value >= 0 && value < bones.size())
                {
                    return bones.get(value);
                }
            }
        }

        return super.getStencilValue(value);
    }
}
