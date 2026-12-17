package mchorse.blockbuster.utils;

import java.awt.image.BufferedImage;
import java.io.File;

public class TextureUtils
{
    public static File getFirstAvailableFile(File folder, String name)
    {
        File file = new File(folder, name + ".png");
        int index = 0;

        while (file.exists())
        {
            index += 1;
            file = new File(folder, name + index + ".png");
        }

        return file;
    }

    public static byte[] bytesFromBuffer(BufferedImage image)
    {
        int w = image.getWidth();
        int h = image.getHeight();

        byte[] buffer = new byte[w * h * 4];
        int[] pixels = new int[w * h];

        image.getRGB(0, 0, w, h, pixels, 0, w);

        int i = 0;

        for (int y = 0; y < h; y++)
        {
            for (int x = 0; x < w; x++)
            {
                int pixel = pixels[y * w + x];

                buffer[i++] = (byte) ((pixel >> 16) & 0xFF);
                buffer[i++] = (byte) ((pixel >> 8) & 0xFF);
                buffer[i++] = (byte) (pixel & 0xFF);
                buffer[i++] = (byte) ((pixel >> 24) & 0xFF);
            }
        }

        return buffer;
    }

    public static int[] argbFromRgba(byte[] rgba, int width, int height)
    {
        int[] pixels = new int[width * height];

        for (int i = 0; i < pixels.length; i++)
        {
            int r = rgba[i * 4] & 0xFF;
            int g = rgba[i * 4 + 1] & 0xFF;
            int b = rgba[i * 4 + 2] & 0xFF;
            int a = rgba[i * 4 + 3] & 0xFF;

            pixels[i] = (a << 24) | (r << 16) | (g << 8) | b;
        }

        return pixels;
    }

    public static BufferedImage imageFromRgba(byte[] rgba, int width, int height)
    {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        image.setRGB(0, 0, width, height, argbFromRgba(rgba, width, height), 0, width);

        return image;
    }
}
