package mchorse.mclib.client.gui.framework.elements.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.utils.Area;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.MathUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.function.ToIntFunction;

public class GuiDraw
{
    private final static Stack<Area> scissors = new Stack<Area>();

    private static GuiGraphics drawContext;

    public static void bindDrawContext(GuiGraphics context)
    {
        drawContext = context;
    }

    public static GuiGraphics getDrawContext()
    {
        return drawContext;
    }

    public static void flush()
    {
        if (drawContext != null)
        {
            drawContext.flush();
        }
    }

    public static Matrix4f flattenDepth(Matrix4f matrix)
    {
        return matrix.m20(0F).m21(0F).m22(0F).m23(0F);
    }

    public static void clearDepth()
    {
        if (drawContext != null)
        {
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        }
    }

    private static Matrix4f matrix()
    {
        return drawContext == null ? null : drawContext.pose().last().pose();
    }

    public static void drawBuffer(BufferBuilder buffer)
    {
        MeshData mesh = buffer.build();

        if (mesh != null)
        {
            BufferUploader.drawWithShader(mesh);
        }
    }

    private static void vertex(BufferBuilder buffer, float x, float y, float z, float r, float g, float b, float a)
    {
        Matrix4f m = matrix();

        if (m == null)
        {
            buffer.addVertex(x, y, z).setColor(r, g, b, a);
        }
        else
        {
            buffer.addVertex(m, x, y, z).setColor(r, g, b, a);
        }
    }

    private static void vertex(BufferBuilder buffer, float x, float y, float z, float u, float v)
    {
        Matrix4f m = matrix();

        if (m == null)
        {
            buffer.addVertex(x, y, z).setUv(u, v);
        }
        else
        {
            buffer.addVertex(m, x, y, z).setUv(u, v);
        }
    }

    public static void bindColor(int color)
    {
        if (drawContext == null)
        {
            return;
        }

        float a = (color >> 24 & 255) / 255F;
        float r = (color >> 16 & 255) / 255F;
        float g = (color >> 8 & 255) / 255F;
        float b = (color & 255) / 255F;

        RenderSystem.setShaderColor(r, g, b, a);
    }

    public static void resetColor()
    {
        if (drawContext == null)
        {
            return;
        }

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    public static void drawRect(int left, int top, int right, int bottom, int color)
    {
        if (drawContext == null)
        {
            return;
        }

        if (left < right)
        {
            int i = left;
            left = right;
            right = i;
        }

        if (top < bottom)
        {
            int j = top;
            top = bottom;
            bottom = j;
        }

        float a = (color >> 24 & 255) / 255.0F;
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        vertex(buffer, left, bottom, 0, r, g, b, a);
        vertex(buffer, right, bottom, 0, r, g, b, a);
        vertex(buffer, right, top, 0, r, g, b, a);
        vertex(buffer, left, top, 0, r, g, b, a);
        drawBuffer(buffer);

        RenderSystem.disableBlend();
    }

    /* Scissoring */

    public static void scissor(int x, int y, int w, int h, GuiContext context)
    {
        scissor(context.globalX(x), context.globalY(y), w, h, context.screen.width, context.screen.height);
    }

    /**
     * Scissor (clip) the screen
     */
    public static void scissor(int x, int y, int w, int h, int sw, int sh)
    {
        Area scissor = scissors.isEmpty() ? null : scissors.peek();

        /* If it was scissored before, then clamp to the bounds of the last one */
        if (scissor != null)
        {
            Area clamped = clampScissor(scissor, x, y, w, h);

            x = clamped.x;
            y = clamped.y;
            w = clamped.w;
            h = clamped.h;
        }

        scissor = new Area(x, y, w, h);
        scissorArea(x, y, w, h, sw, sh);
        scissors.add(scissor);
    }

    public static Area clampScissor(Area scissor, int x, int y, int w, int h)
    {
        w += Math.min(x - scissor.x, 0);
        h += Math.min(y - scissor.y, 0);
        x = MathUtils.clamp(x, scissor.x, scissor.ex());
        y = MathUtils.clamp(y, scissor.y, scissor.ey());
        w = MathUtils.clamp(w, 0, scissor.ex() - x);
        h = MathUtils.clamp(h, 0, scissor.ey() - y);

        return new Area(x, y, w, h);
    }

    private static void scissorArea(int x, int y, int w, int h, int sw, int sh)
    {
        /* Clipping area around scroll area */
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getWindow() == null)
        {
            return;
        }

        int[] rect = computeScissorArea(x, y, w, h, sw, sh, mc.getWindow().getWidth(), mc.getWindow().getHeight());

        RenderSystem.enableScissor(rect[0], rect[1], rect[2], rect[3]);
    }

    public static int[] computeScissorArea(int x, int y, int w, int h, int sw, int sh, int displayW, int displayH)
    {
        float rx = (float) Math.ceil(displayW / (double) sw);
        float ry = (float) Math.ceil(displayH / (double) sh);

        int xx = (int) (x * rx);
        int yy = (int) (displayH - (y + h) * ry);
        int ww = (int) (w * rx);
        int hh = (int) (h * ry);

        if (ww == 0 || hh == 0)
        {
            return new int[] {0, 0, 1, 1};
        }

        return new int[] {xx, yy, ww, hh};
    }

    public static void unscissor(GuiContext context)
    {
        unscissor(context.screen.width, context.screen.height);
    }

    public static void unscissor(int sw, int sh)
    {
        scissors.pop();

        if (scissors.isEmpty())
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.getWindow() != null)
            {
                RenderSystem.disableScissor();
            }
        }
        else
        {
            Area area = scissors.peek();

            scissorArea(area.x, area.y, area.w, area.h, sw, sh);
        }
    }

    /* Gradients */

    public static void drawHorizontalGradientRect(int left, int top, int right, int bottom, int startColor, int endColor)
    {
        drawHorizontalGradientRect(left, top, right, bottom, startColor, endColor, 0);
    }

    public static void drawHorizontalGradientRect(int left, int top, int right, int bottom, int startColor, int endColor, float zLevel)
    {
        if (drawContext == null)
        {
            return;
        }

        float a1 = (startColor >> 24 & 255) / 255.0F;
        float r1 = (startColor >> 16 & 255) / 255.0F;
        float g1 = (startColor >> 8 & 255) / 255.0F;
        float b1 = (startColor & 255) / 255.0F;
        float a2 = (endColor >> 24 & 255) / 255.0F;
        float r2 = (endColor >> 16 & 255) / 255.0F;
        float g2 = (endColor >> 8 & 255) / 255.0F;
        float b2 = (endColor & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        vertex(buffer, right, top, zLevel, r2, g2, b2, a2);
        vertex(buffer, left, top, zLevel, r1, g1, b1, a1);
        vertex(buffer, left, bottom, zLevel, r1, g1, b1, a1);
        vertex(buffer, right, bottom, zLevel, r2, g2, b2, a2);
        drawBuffer(buffer);

        RenderSystem.disableBlend();
    }

    public static void drawVerticalGradientRect(int left, int top, int right, int bottom, int startColor, int endColor)
    {
        drawVerticalGradientRect(left, top, right, bottom, startColor, endColor, 0);
    }

    public static void drawVerticalGradientRect(int left, int top, int right, int bottom, int startColor, int endColor, float zLevel)
    {
        if (drawContext == null)
        {
            return;
        }

        float a1 = (startColor >> 24 & 255) / 255.0F;
        float r1 = (startColor >> 16 & 255) / 255.0F;
        float g1 = (startColor >> 8 & 255) / 255.0F;
        float b1 = (startColor & 255) / 255.0F;
        float a2 = (endColor >> 24 & 255) / 255.0F;
        float r2 = (endColor >> 16 & 255) / 255.0F;
        float g2 = (endColor >> 8 & 255) / 255.0F;
        float b2 = (endColor & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        vertex(buffer, right, top, zLevel, r1, g1, b1, a1);
        vertex(buffer, left, top, zLevel, r1, g1, b1, a1);
        vertex(buffer, left, bottom, zLevel, r2, g2, b2, a2);
        vertex(buffer, right, bottom, zLevel, r2, g2, b2, a2);
        drawBuffer(buffer);

        RenderSystem.disableBlend();
    }

    /* Billboards (textured quads) */

    public static void drawBillboard(int x, int y, int u, int v, int w, int h, int textureW, int textureH)
    {
        drawBillboard(x, y, u, v, w, h, textureW, textureH, 0);
    }

    /**
     * Draw a textured quad with given UV, dimensions and custom texture size
     */
    public static void drawBillboard(int x, int y, int u, int v, int w, int h, int textureW, int textureH, float z)
    {
        if (drawContext == null)
        {
            return;
        }

        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        drawBillboard(buffer, x, y, u, v, w, h, textureW, textureH, z);
        drawBuffer(buffer);
    }

    public static void drawBillboard(BufferBuilder buffer, int x, int y, int u, int v, int w, int h, int textureW, int textureH, float z)
    {
        float tw = 1F / textureW;
        float th = 1F / textureH;

        vertex(buffer, x, y + h, z, u * tw, (v + h) * th);
        vertex(buffer, x + w, y + h, z, (u + w) * tw, (v + h) * th);
        vertex(buffer, x + w, y, z, (u + w) * tw, v * th);
        vertex(buffer, x, y, z, u * tw, v * th);
    }

    public static void drawBillboard(int x, int y, int u, int v, int w, int h, int textureW, int textureH, int tu, int tv)
    {
        drawBillboard(x, y, u, v, w, h, textureW, textureH, tu, tv, 0);
    }

    /**
     * Draw a textured quad with given UV, dimensions and custom texture size
     */
    public static void drawBillboard(int x, int y, int u, int v, int w, int h, int textureW, int textureH, int tu, int tv, float z)
    {
        if (drawContext == null)
        {
            return;
        }

        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        drawBillboard(buffer, x, y, u, v, w, h, textureW, textureH, tu, tv, z);
        drawBuffer(buffer);
    }

    public static void drawBillboard(BufferBuilder buffer, int x, int y, int u, int v, int w, int h, int textureW, int textureH, int tu, int tv, float z)
    {
        float tw = 1F / textureW;
        float th = 1F / textureH;

        vertex(buffer, x, y + h, z, u * tw, tv * th);
        vertex(buffer, x + w, y + h, z, tu * tw, tv * th);
        vertex(buffer, x + w, y, z, tu * tw, v * th);
        vertex(buffer, x, y, z, u * tw, v * th);
    }

    /* Borders and outlines */

    public static int drawBorder(Area area, int color)
    {
        if (!McLib.enableBorders.get())
        {
            area.draw(color);

            return 0;
        }

        area.draw(0xff000000);
        area.draw(color, 1);

        return 1;
    }

    public static void drawOutlineCenter(int x, int y, int offset, int color)
    {
        drawOutlineCenter(x, y, offset, color, 1);
    }

    public static void drawOutlineCenter(int x, int y, int offset, int color, int border)
    {
        drawOutline(x - offset, y - offset, x + offset, y + offset, color, border);
    }

    public static void drawOutline(int left, int top, int right, int bottom, int color)
    {
        drawOutline(left, top, right, bottom, color, 1);
    }

    /**
     * Draw rectangle outline with given border
     */
    public static void drawOutline(int left, int top, int right, int bottom, int color, int border)
    {
        drawRect(left, top, left + border, bottom, color);
        drawRect(right - border, top, right, bottom, color);
        drawRect(left + border, top, right - border, top + border, color);
        drawRect(left + border, bottom - border, right - border, bottom, color);
    }

    public static void drawOutlinedIcon(Icon icon, int x, int y, int color)
    {
        drawOutlinedIcon(icon, x, y, color, 0F, 0F);
    }

    public static void drawOutlinedIcon(Icon icon, int x, int y, int color, float ax, float ay)
    {
        RenderSystem.setShaderColor(0, 0, 0, 1);
        icon.render(x - 1, y, ax, ay);
        icon.render(x + 1, y, ax, ay);
        icon.render(x, y - 1, ax, ay);
        icon.render(x, y + 1, ax, ay);
        bindColor(color);
        icon.render(x, y, ax, ay);
        resetColor();
    }

    public static void drawLockedArea(GuiElement element)
    {
        drawLockedArea(element, 0);
    }

    public static void drawLockedArea(GuiElement element, int padding)
    {
        if (!element.isEnabled())
        {
            element.area.draw(ColorUtils.HALF_BLACK, padding);

            GuiDraw.drawOutlinedIcon(Icons.LOCKED, element.area.mx(), element.area.my(), 0xffffffff, 0.5F, 0.5F);
        }
    }

    /* Drop shadows */

    public static void drawDropShadow(int left, int top, int right, int bottom, int offset, int opaque, int shadow)
    {
        if (drawContext == null)
        {
            return;
        }

        left -= offset;
        top -= offset;
        right += offset;
        bottom += offset;

        float a1 = (opaque >> 24 & 255) / 255.0F;
        float r1 = (opaque >> 16 & 255) / 255.0F;
        float g1 = (opaque >> 8 & 255) / 255.0F;
        float b1 = (opaque & 255) / 255.0F;
        float a2 = (shadow >> 24 & 255) / 255.0F;
        float r2 = (shadow >> 16 & 255) / 255.0F;
        float g2 = (shadow >> 8 & 255) / 255.0F;
        float b2 = (shadow & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        /* Draw opaque part */
        vertex(buffer, right - offset, top + offset, 0, r1, g1, b1, a1);
        vertex(buffer, left + offset, top + offset, 0, r1, g1, b1, a1);
        vertex(buffer, left + offset, bottom - offset, 0, r1, g1, b1, a1);
        vertex(buffer, right - offset, bottom - offset, 0, r1, g1, b1, a1);

        /* Draw top shadow */
        vertex(buffer, right, top, 0, r2, g2, b2, a2);
        vertex(buffer, left, top, 0, r2, g2, b2, a2);
        vertex(buffer, left + offset, top + offset, 0, r1, g1, b1, a1);
        vertex(buffer, right - offset, top + offset, 0, r1, g1, b1, a1);

        /* Draw bottom shadow */
        vertex(buffer, right - offset, bottom - offset, 0, r1, g1, b1, a1);
        vertex(buffer, left + offset, bottom - offset, 0, r1, g1, b1, a1);
        vertex(buffer, left, bottom, 0, r2, g2, b2, a2);
        vertex(buffer, right, bottom, 0, r2, g2, b2, a2);

        /* Draw left shadow */
        vertex(buffer, left + offset, top + offset, 0, r1, g1, b1, a1);
        vertex(buffer, left, top, 0, r2, g2, b2, a2);
        vertex(buffer, left, bottom, 0, r2, g2, b2, a2);
        vertex(buffer, left + offset, bottom - offset, 0, r1, g1, b1, a1);

        /* Draw right shadow */
        vertex(buffer, right, top, 0, r2, g2, b2, a2);
        vertex(buffer, right - offset, top + offset, 0, r1, g1, b1, a1);
        vertex(buffer, right - offset, bottom - offset, 0, r1, g1, b1, a1);
        vertex(buffer, right, bottom, 0, r2, g2, b2, a2);

        drawBuffer(buffer);

        RenderSystem.disableBlend();
    }

    public static void drawDropCircleShadow(int x, int y, int radius, int segments, int opaque, int shadow)
    {
        float a1 = (opaque >> 24 & 255) / 255.0F;
        float r1 = (opaque >> 16 & 255) / 255.0F;
        float g1 = (opaque >> 8 & 255) / 255.0F;
        float b1 = (opaque & 255) / 255.0F;
        float a2 = (shadow >> 24 & 255) / 255.0F;
        float r2 = (shadow >> 16 & 255) / 255.0F;
        float g2 = (shadow >> 8 & 255) / 255.0F;
        float b2 = (shadow & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);

        vertex(buffer, x, y, 0, r1, g1, b1, a1);

        for (int i = 0; i <= segments; i ++)
        {
            double a = i / (double) segments * Math.PI * 2 - Math.PI / 2;

            vertex(buffer, (float) (x - Math.cos(a) * radius), (float) (y + Math.sin(a) * radius), 0, r2, g2, b2, a2);
        }

        drawBuffer(buffer);

        RenderSystem.disableBlend();
    }

    public static void drawDropCircleShadow(int x, int y, int radius, int offset, int segments, int opaque, int shadow)
    {
        if (drawContext == null)
        {
            return;
        }

        if (offset >= radius)
        {
            drawDropCircleShadow(x, y, radius, segments, opaque, shadow);

            return;
        }

        float a1 = (opaque >> 24 & 255) / 255.0F;
        float r1 = (opaque >> 16 & 255) / 255.0F;
        float g1 = (opaque >> 8 & 255) / 255.0F;
        float b1 = (opaque & 255) / 255.0F;
        float a2 = (shadow >> 24 & 255) / 255.0F;
        float r2 = (shadow >> 16 & 255) / 255.0F;
        float g2 = (shadow >> 8 & 255) / 255.0F;
        float b2 = (shadow & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tessellator = Tesselator.getInstance();
        /* Draw opaque base */
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        vertex(buffer, x, y, 0, r1, g1, b1, a1);

        for (int i = 0; i <= segments; i ++)
        {
            double a = i / (double) segments * Math.PI * 2 - Math.PI / 2;

            vertex(buffer, (float) (x - Math.cos(a) * offset), (float) (y + Math.sin(a) * offset), 0, r1, g1, b1, a1);
        }

        drawBuffer(buffer);

        /* Draw outer shadow */
        buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < segments; i ++)
        {
            double alpha1 = i / (double) segments * Math.PI * 2 - Math.PI / 2;
            double alpha2 = (i + 1) / (double) segments * Math.PI * 2 - Math.PI / 2;

            vertex(buffer, (float) (x - Math.cos(alpha2) * offset), (float) (y + Math.sin(alpha2) * offset), 0, r1, g1, b1, a1);
            vertex(buffer, (float) (x - Math.cos(alpha1) * offset), (float) (y + Math.sin(alpha1) * offset), 0, r1, g1, b1, a1);
            vertex(buffer, (float) (x - Math.cos(alpha1) * radius), (float) (y + Math.sin(alpha1) * radius), 0, r2, g2, b2, a2);
            vertex(buffer, (float) (x - Math.cos(alpha2) * radius), (float) (y + Math.sin(alpha2) * radius), 0, r2, g2, b2, a2);
        }

        drawBuffer(buffer);

        RenderSystem.disableBlend();
    }

    /* Text */

    public static ToIntFunction<String> widthOverride;

    public static int textWidth(Font font, String text)
    {
        if (font == null)
        {
            return widthOverride == null ? 0 : widthOverride.applyAsInt(text);
        }

        return font.width(text);
    }

    public static int fontHeight(Font font)
    {
        return font == null ? 9 : font.lineHeight;
    }

    public static void drawString(Font font, String text, int x, int y, int color, boolean shadow)
    {
        if (drawContext != null && font != null)
        {
            PoseStack matrices = drawContext.pose();

            matrices.pushPose();
            flattenDepth(matrices.last().pose());
            drawContext.drawString(font, text, x, y, color, shadow);
            matrices.popPose();

            flush();
        }
    }

    public static void drawString(Font font, String text, int x, int y, int color)
    {
        drawString(font, text, x, y, color, false);
    }

    public static void drawStringWithShadow(Font font, String text, int x, int y, int color)
    {
        drawString(font, text, x, y, color, true);
    }

    public static void drawCenteredString(Font font, String text, int x, int y, int color)
    {
        drawString(font, text, x - textWidth(font, text) / 2, y, color, true);
    }

    public static int drawMultiText(Font font, String text, int x, int y, int color, int width)
    {
        return drawMultiText(font, text, x, y, color, width, 12);
    }

    public static int drawMultiText(Font font, String text, int x, int y, int color, int width, int lineHeight)
    {
        return drawMultiText(font, text, x, y, color, width, lineHeight, 0F, 0F);
    }

    public static int drawMultiText(Font font, String text, int x, int y, int color, int width, int lineHeight, float ax, float ay)
    {
        List<String> list = listFormattedStringToWidth(text, width, s -> textWidth(font, s));
        int h = (lineHeight * (list.size() - 1)) + fontHeight(font);

        y -= h * ay;

        for (String string : list)
        {
            drawString(font, string, (int) (x + (width - textWidth(font, string)) * ax), y, color, true);

            y += lineHeight;
        }

        return h;
    }

    public static void drawTextBackground(Font font, String text, int x, int y, int color, int background)
    {
        drawTextBackground(font, text, x, y, color, background, 3);
    }

    public static void drawTextBackground(Font font, String text, int x, int y, int color, int background, int offset)
    {
        drawTextBackground(font, text, x, y, color, background, offset, true);
    }

    public static void drawTextBackground(Font font, String text, int x, int y, int color, int background, int offset, boolean shadow)
    {
        int a = background >> 24 & 0xff;

        if (a != 0)
        {
            drawRect(x - offset, y - offset, x + textWidth(font, text) + offset, y + fontHeight(font) + offset, background);
        }

        drawString(font, text, x, y, color, shadow);
    }

    public static List<String> listFormattedStringToWidth(String str, int wrapWidth, ToIntFunction<String> width)
    {
        List<String> list = new ArrayList<String>();

        for (String line : wrapFormattedStringToWidth(str, wrapWidth, width).split("\n"))
        {
            list.add(line);
        }

        return list;
    }

    public static String wrapFormattedStringToWidth(String str, int wrapWidth, ToIntFunction<String> width)
    {
        int i = sizeStringToWidth(str, wrapWidth, width);

        if (str.length() <= i)
        {
            return str;
        }

        String s = str.substring(0, i);
        char c0 = str.charAt(i);
        boolean flag = c0 == ' ' || c0 == '\n';
        String s1 = getFormatFromString(s) + str.substring(i + (flag ? 1 : 0));

        return s + "\n" + wrapFormattedStringToWidth(s1, wrapWidth, width);
    }

    private static int sizeStringToWidth(String str, int wrapWidth, ToIntFunction<String> width)
    {
        int i = str.length();
        int j = 0;
        int k = 0;
        int l = -1;

        for (boolean flag = false; k < i; ++k)
        {
            char c0 = str.charAt(k);

            switch (c0)
            {
                case '\n':
                    --k;
                    break;
                case ' ':
                    l = k;
                default:
                    j += width.applyAsInt(String.valueOf(c0));

                    if (flag)
                    {
                        ++j;
                    }

                    break;
                case '§':
                    if (k < i - 1)
                    {
                        ++k;
                        char c1 = str.charAt(k);

                        if (c1 != 'l' && c1 != 'L')
                        {
                            if (c1 == 'r' || c1 == 'R' || isFormatColor(c1))
                            {
                                flag = false;
                            }
                        }
                        else
                        {
                            flag = true;
                        }
                    }
            }

            if (c0 == '\n')
            {
                ++k;
                l = k;
                break;
            }

            if (j > wrapWidth)
            {
                break;
            }
        }

        return k != i && l != -1 && l < k ? l : k;
    }

    public static String getFormatFromString(String text)
    {
        String s = "";
        int i = -1;
        int j = text.length();

        while ((i = text.indexOf('§', i + 1)) != -1)
        {
            if (i < j - 1)
            {
                char c0 = text.charAt(i + 1);

                if (isFormatColor(c0))
                {
                    s = "§" + c0;
                }
                else if (isFormatSpecial(c0))
                {
                    s = s + "§" + c0;
                }
            }
        }

        return s;
    }

    private static boolean isFormatColor(char colorChar)
    {
        return colorChar >= '0' && colorChar <= '9' || colorChar >= 'a' && colorChar <= 'f' || colorChar >= 'A' && colorChar <= 'F';
    }

    private static boolean isFormatSpecial(char formatChar)
    {
        return formatChar >= 'k' && formatChar <= 'o' || formatChar >= 'K' && formatChar <= 'O' || formatChar == 'r' || formatChar == 'R';
    }

    /* Custom background */

    public static void drawCustomBackground(int x, int y, int width, int height)
    {
        if (drawContext == null)
        {
            return;
        }

        ResourceLocation background = McLib.backgroundImage.get();
        int color = McLib.backgroundColor.get();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (background == null)
        {
            drawRect(x, y, x + width, y + height, color);
        }
        else
        {
            RenderSystem.setShaderTexture(0, background.toIdentifier());
            bindColor(color);
            GuiDraw.drawBillboard(x, y, 0, 0, width, height, width, height);
            resetColor();
        }

        RenderSystem.disableBlend();
    }

    public static void drawRepeatBillboard(int x, int y, int w, int h, int u, int v, int tileW, int tileH, int tw, int th)
    {
        if (drawContext == null)
        {
            return;
        }

        int countX = ((w - 1) / tileW) + 1;
        int countY = ((h - 1) / tileH) + 1;
        int fillerX = w - (countX - 1) * tileW;
        int fillerY = h - (countY - 1) * tileH;

        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        for (int i = 0, c = countX * countY; i < c; i ++)
        {
            int ix = i % countX;
            int iy = i / countX;
            int xx = x + ix * tileW;
            int yy = y + iy * tileH;
            int xw = ix == countX - 1 ? fillerX : tileW;
            int yh = iy == countY - 1 ? fillerY : tileH;

            drawBillboard(buffer, xx, yy, u, v, xw, yh, tw, th, 0);
        }

        drawBuffer(buffer);
    }
}
