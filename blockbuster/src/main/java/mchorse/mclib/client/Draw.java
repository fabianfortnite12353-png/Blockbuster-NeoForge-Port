package mchorse.mclib.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

public final class Draw
{
    private Draw()
    {
    }

    public static void point(PoseStack matrices)
    {
        final float outer = 0.012F;
        final float inner = 0.010F;

        cube(matrices, -outer, -outer, -outer, outer, outer, outer, 0F, 0F, 0F, 1F);
        cube(matrices, -inner, -inner, -inner, inner, inner, inner, 1F, 1F, 1F, 1F);
    }

    public static void axis(PoseStack matrices, float length)
    {
        try
        {
            Matrix4f matrix = matrices.last().pose();
            Tesselator tessellator = Tesselator.getInstance();

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            RenderSystem.lineWidth(5);
            BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
            buffer.addVertex(matrix, 0, 0, 0).setColor(0F, 0F, 0F, 1F);
            buffer.addVertex(matrix, length, 0, 0).setColor(0F, 0F, 0F, 1F);
            buffer.addVertex(matrix, 0, 0, 0).setColor(0F, 0F, 0F, 1F);
            buffer.addVertex(matrix, 0, length, 0).setColor(0F, 0F, 0F, 1F);
            buffer.addVertex(matrix, 0, 0, 0).setColor(0F, 0F, 0F, 1F);
            buffer.addVertex(matrix, 0, 0, length).setColor(0F, 0F, 0F, 1F);
            BufferUploader.drawWithShader(buffer.buildOrThrow());

            RenderSystem.lineWidth(3);
            buffer = tessellator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
            buffer.addVertex(matrix, 0, 0, 0).setColor(1F, 0F, 0F, 1F);
            buffer.addVertex(matrix, length, 0, 0).setColor(1F, 0F, 0F, 1F);
            buffer.addVertex(matrix, 0, 0, 0).setColor(0F, 1F, 0F, 1F);
            buffer.addVertex(matrix, 0, length, 0).setColor(0F, 1F, 0F, 1F);
            buffer.addVertex(matrix, 0, 0, 0).setColor(0F, 0F, 1F, 1F);
            buffer.addVertex(matrix, 0, 0, length).setColor(0F, 0F, 1F, 1F);
            BufferUploader.drawWithShader(buffer.buildOrThrow());

            RenderSystem.lineWidth(1);

            point(matrices);
        }
        catch (Exception e)
        {
        }
    }

    public static void cube(PoseStack matrices, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float red, float green, float blue, float alpha)
    {
        try
        {
            Matrix4f m = matrices.last().pose();
            Tesselator tessellator = Tesselator.getInstance();

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            /* Top */
            buffer.addVertex(m, minX, maxY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, minX, maxY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, maxY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, maxY, minZ).setColor(red, green, blue, alpha);

            /* Bottom */
            buffer.addVertex(m, minX, minY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, minY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, minY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, minX, minY, maxZ).setColor(red, green, blue, alpha);

            /* Left */
            buffer.addVertex(m, minX, maxY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, minX, minY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, minX, minY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, minX, maxY, maxZ).setColor(red, green, blue, alpha);

            /* Right */
            buffer.addVertex(m, maxX, maxY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, maxY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, minY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, minY, minZ).setColor(red, green, blue, alpha);

            /* Front */
            buffer.addVertex(m, minX, maxY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, maxY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, minY, minZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, minX, minY, minZ).setColor(red, green, blue, alpha);

            /* Back */
            buffer.addVertex(m, minX, maxY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, minX, minY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, minY, maxZ).setColor(red, green, blue, alpha);
            buffer.addVertex(m, maxX, maxY, maxZ).setColor(red, green, blue, alpha);

            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }
        catch (Exception e)
        {
        }
    }
}
