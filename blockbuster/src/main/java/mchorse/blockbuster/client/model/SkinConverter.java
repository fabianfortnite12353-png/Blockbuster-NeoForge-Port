package mchorse.blockbuster.client.model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;

public class SkinConverter
{
    public static boolean isValidAspect(int w, int h)
    {
        boolean one = w == h;

        return w % 64 == 0 && h % (one ? 64 : 32) == 0 && (one || w == h * 2);
    }

    public static BufferedImage convert(BufferedImage image, boolean steve)
    {
        int w = image.getWidth();
        int h = image.getHeight();

        BufferedImage target;

        if (steve)
        {
            /* Convert to 64x64 */
            target = new BufferedImage(w, h * 2, BufferedImage.TYPE_INT_ARGB);

            Graphics graphics = target.getGraphics();
            float s = w / 64F;

            /* These coordinates were copied from ImageBufferDownload class */
            graphics.drawImage(image, 0, 0, null);
            graphics.setColor(new Color(0, 0, 0, 0));
            graphics.fillRect(0, h / 2, w, h / 2);
            drawImage(graphics, target, 24, 48, 20, 52, 4, 16, 8, 20, s);
            drawImage(graphics, target, 28, 48, 24, 52, 8, 16, 12, 20, s);
            drawImage(graphics, target, 20, 52, 16, 64, 8, 20, 12, 32, s);
            drawImage(graphics, target, 24, 52, 20, 64, 4, 20, 8, 32, s);
            drawImage(graphics, target, 28, 52, 24, 64, 0, 20, 4, 32, s);
            drawImage(graphics, target, 32, 52, 28, 64, 12, 20, 16, 32, s);
            drawImage(graphics, target, 40, 48, 36, 52, 44, 16, 48, 20, s);
            drawImage(graphics, target, 44, 48, 40, 52, 48, 16, 52, 20, s);
            drawImage(graphics, target, 36, 52, 32, 64, 48, 20, 52, 32, s);
            drawImage(graphics, target, 40, 52, 36, 64, 44, 20, 48, 32, s);
            drawImage(graphics, target, 44, 52, 40, 64, 40, 20, 44, 32, s);
            drawImage(graphics, target, 48, 52, 44, 64, 52, 20, 56, 32, s);
        }
        else
        {
            /* Else, convert from 64x64 to 64x32 */
            target = new BufferedImage(w, h / 2, BufferedImage.TYPE_INT_ARGB);

            Graphics graphics = target.getGraphics();
            graphics.drawImage(image, 0, 0, (ImageObserver) null);
        }

        return target;
    }

    private static void drawImage(Graphics graphics, BufferedImage image, float a1, float a2, float b1, float b2, float c1, float c2, float d1, float d2, float s)
    {
        graphics.drawImage(image, (int) (a1 * s), (int) (a2 * s), (int) (b1 * s), (int) (b2 * s), (int) (c1 * s), (int) (c2 * s), (int) (d1 * s), (int) (d2 * s), null);
    }
}
