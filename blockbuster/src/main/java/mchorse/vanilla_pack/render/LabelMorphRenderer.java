package mchorse.vanilla_pack.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.Color;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.MathUtils;
import mchorse.mclib.utils.TextUtils;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import mchorse.vanilla_pack.morphs.LabelMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

public class LabelMorphRenderer implements IMorphRenderer<LabelMorph>
{
    public static final float WORLD_SCALE = 1F / 6F / 8F;

    public static final int LINE_HEIGHT = 12;

    public static final int MIN_WRAP_WIDTH = 6;

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(LabelMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        PoseStack matrices = context.matrices;
        int light = VanillaPackMorphRenderers.lightOf(morph.lighting, context.light);

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            if (morph.billboard && mc.getEntityRenderDispatcher() != null)
            {
                matrices.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
                matrices.scale(-WORLD_SCALE, -WORLD_SCALE, WORLD_SCALE);
            }
            else
            {
                matrices.scale(WORLD_SCALE, -WORLD_SCALE, WORLD_SCALE);
            }

            this.renderString(morph, matrices, context.consumers, light, false);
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
    public void renderOnScreen(LabelMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();

        if (dc == null)
        {
            return;
        }

        PoseStack matrices = dc.pose();
        MultiBufferSource.BufferSource consumers = dc.bufferSource();

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, 10);

            this.renderString(morph, matrices, consumers, MorphRenderContext.FULL_BRIGHT, true);

            consumers.endBatch();
        }
        finally
        {
            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Shared body                                                           */
    /* --------------------------------------------------------------------- */

    public void renderString(LabelMorph morph, PoseStack matrices, MultiBufferSource consumers, int light, boolean gui)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.font == null)
        {
            return;
        }

        Font font = mc.font;
        String text = TextUtils.processColoredText(morph.label == null ? "" : morph.label);

        if (morph.max <= 0)
        {
            int w = font.width(text);
            int x = -(int) (w * morph.anchorX);
            int y = -(int) (font.lineHeight * morph.anchorY);

            this.drawShadow(morph, matrices, consumers, light, gui, x, y, w, font.lineHeight);

            if (morph.shadow)
            {
                matrices.pushPose();
                matrices.translate(morph.shadowX, morph.shadowY, -0.1F);
                font.drawInBatch(text, x, y, opaque(morph.shadowColor), false, matrix(matrices), consumers, Font.DisplayMode.NORMAL, 0, light);
                matrices.popPose();
            }

            font.drawInBatch(text, x, y, opaque(morph.color), false, matrix(matrices), consumers, Font.DisplayMode.NORMAL, 0, light);
        }
        else
        {
            int max = wrapWidth(font, text, morph.max);
            List<FormattedCharSequence> labels = font.split(FormattedText.of(text), max);
            int h = blockHeight(labels.size(), font.lineHeight);
            int y = -(int) (h * morph.anchorY);

            this.drawShadow(morph, matrices, consumers, light, gui, -(int) (max * morph.anchorX), y, max, h);

            if (morph.shadow)
            {
                matrices.pushPose();
                matrices.translate(morph.shadowX, morph.shadowY, -0.1F);

                int shadowY = y;

                for (FormattedCharSequence label : labels)
                {
                    int w = font.width(label);

                    font.drawInBatch(label, -(int) (w * morph.anchorX), shadowY, opaque(morph.shadowColor), false, matrix(matrices), consumers, Font.DisplayMode.NORMAL, 0, light);
                    shadowY += LINE_HEIGHT;
                }

                matrices.popPose();
            }

            for (FormattedCharSequence label : labels)
            {
                int w = font.width(label);

                font.drawInBatch(label, -(int) (w * morph.anchorX), y, opaque(morph.color), false, matrix(matrices), consumers, Font.DisplayMode.NORMAL, 0, light);
                y += LINE_HEIGHT;
            }
        }
    }

    protected void drawShadow(LabelMorph morph, PoseStack matrices, MultiBufferSource consumers, int light, boolean gui, int x, int y, int w, int h)
    {
        Color color = ColorUtils.COLOR.set(morph.background, true);

        if (color.a <= 0)
        {
            return;
        }

        float o = morph.offset;

        matrices.pushPose();
        matrices.translate(0, 0, -0.2F);

        try
        {
            if (gui)
            {
                GuiGraphics dc = GuiDraw.getDrawContext();

                if (dc != null)
                {
                    dc.fill((int) (x - o), (int) (y - o), (int) (x + w + o), (int) (y + h + o), morph.background);
                }
            }
            else
            {
                VertexConsumer buffer = consumers.getBuffer(RenderType.textBackground());
                Matrix4f matrix = matrix(matrices);

                buffer.addVertex(matrix, x + w + o, y - o, 0).setColor(color.r, color.g, color.b, color.a).setLight(light);
                buffer.addVertex(matrix, x - o, y - o, 0).setColor(color.r, color.g, color.b, color.a).setLight(light);
                buffer.addVertex(matrix, x - o, y + h + o, 0).setColor(color.r, color.g, color.b, color.a).setLight(light);
                buffer.addVertex(matrix, x + w + o, y + h + o, 0).setColor(color.r, color.g, color.b, color.a).setLight(light);
            }
        }
        finally
        {
            matrices.popPose();
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static int opaque(int color)
    {
        return (color & 0xfc000000) == 0 ? color | 0xff000000 : color;
    }

    public static int wrapWidth(Font font, String text, int max)
    {
        int min = MIN_WRAP_WIDTH;

        for (int i = 0; i < text.length(); i++)
        {
            min = Math.max(font.width(String.valueOf(text.charAt(i))), min);
        }

        return MathUtils.clamp(max, min, Integer.MAX_VALUE);
    }

    public static int blockHeight(int lines, int fontHeight)
    {
        return MathUtils.clamp(lines - 1, 0, 100) * LINE_HEIGHT + fontHeight;
    }

    private static Matrix4f matrix(PoseStack matrices)
    {
        return matrices.last().pose();
    }
}
