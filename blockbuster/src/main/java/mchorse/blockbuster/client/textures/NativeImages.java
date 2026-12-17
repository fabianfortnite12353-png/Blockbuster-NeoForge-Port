package mchorse.blockbuster.client.textures;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;

public final class NativeImages
{
    private NativeImages()
    {}

    public static NativeImage fromBufferedImage(BufferedImage image)
    {
        int width = image.getWidth();
        int height = image.getHeight();

        NativeImage native_ = new NativeImage(NativeImage.Format.RGBA, width, height, false);

        for (int y = 0; y < height; y++)
        {
            for (int x = 0; x < width; x++)
            {
                native_.setPixelRGBA(x, y, argbToAbgr(image.getRGB(x, y)));
            }
        }

        return native_;
    }

    public static NativeImage fromArgb(int[] pixels, int width, int height)
    {
        NativeImage native_ = new NativeImage(NativeImage.Format.RGBA, width, height, false);

        for (int y = 0; y < height; y++)
        {
            for (int x = 0; x < width; x++)
            {
                int index = y * width + x;
                int argb = pixels != null && index < pixels.length ? pixels[index] : 0;

                native_.setPixelRGBA(x, y, argbToAbgr(argb));
            }
        }

        return native_;
    }

    public static int argbToAbgr(int argb)
    {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;

        return (a << 24) | (b << 16) | (g << 8) | r;
    }
}
