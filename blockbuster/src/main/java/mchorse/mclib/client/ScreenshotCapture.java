package mchorse.mclib.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenshotCapture
{
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");

    public static RenderTarget beginCapture(int width, int height)
    {
        TextureTarget framebuffer = new TextureTarget(width, height, true, Minecraft.ON_OSX);

        framebuffer.setClearColor(0F, 0F, 0F, 0F);
        framebuffer.clear(Minecraft.ON_OSX);
        framebuffer.bindWrite(true);

        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

        return framebuffer;
    }

    public static void saveCapture(RenderTarget framebuffer, File destination)
    {
        int width = framebuffer.width;
        int height = framebuffer.height;

        ByteBuffer buffer = ByteBuffer.allocateDirect(width * height * 4);

        GlStateManager._readPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);

        framebuffer.unbindWrite();
        framebuffer.destroyBuffers();

        RenderSystem.defaultBlendFunc();

        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.getMainRenderTarget() != null)
        {
            mc.getMainRenderTarget().bindWrite(true);
        }

        final int[] pixels = rgbaToArgbFlipped(buffer, width, height);

        Util.ioPool().execute(() ->
        {
            try
            {
                writePng(pixels, width, height, destination);
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
        });
    }

    public static void capture(int width, int height, Runnable draw, File destination)
    {
        InputRenderer.disable();

        RenderTarget framebuffer = beginCapture(width, height);

        try
        {
            draw.run();
        }
        finally
        {
            saveCapture(framebuffer, destination);
        }
    }

    public static int[] rgbaToArgbFlipped(ByteBuffer rgba, int width, int height)
    {
        int[] pixels = new int[width * height];

        for (int y = 0; y < height; y++)
        {
            int srcRow = (height - 1 - y) * width * 4;

            for (int x = 0; x < width; x++)
            {
                int i = srcRow + x * 4;
                int r = rgba.get(i) & 0xff;
                int g = rgba.get(i + 1) & 0xff;
                int b = rgba.get(i + 2) & 0xff;
                int a = rgba.get(i + 3) & 0xff;

                pixels[y * width + x] = (a << 24) | (r << 16) | (g << 8) | b;
            }
        }

        return pixels;
    }

    public static void writePng(int[] argbTopDown, int width, int height, OutputStream out) throws IOException
    {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        image.setRGB(0, 0, width, height, argbTopDown, 0, width);
        ImageIO.write(image, "png", out);
    }

    public static void writePng(int[] argbTopDown, int width, int height, File file) throws IOException
    {
        File parent = file.getParentFile();

        if (parent != null)
        {
            parent.mkdirs();
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        image.setRGB(0, 0, width, height, argbTopDown, 0, width);
        ImageIO.write(image, "png", file);
    }

    public static File getScreenshotFile(File screenshotsDir)
    {
        screenshotsDir.mkdirs();

        String base = DATE_FORMAT.format(new Date());
        int i = 1;

        while (true)
        {
            File file = new File(screenshotsDir, base + (i == 1 ? "" : "_" + i) + ".png");

            if (!file.exists())
            {
                return file;
            }

            i++;
        }
    }

    public static File getScreenshotsDir()
    {
        Minecraft mc = Minecraft.getInstance();
        File run = mc != null ? mc.gameDirectory : new File(".");

        return new File(run, "screenshots");
    }
}
