package mchorse.mclib.utils.resources;

import mchorse.mclib.events.McLibEvents;
import mchorse.mclib.events.MultiskinProcessedEvent;
import mchorse.mclib.utils.Color;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

public class TextureProcessor
{
    private static final Logger LOGGER = LoggerFactory.getLogger("mclib");

    public static Pixels pixels = new Pixels();
    public static Pixels target = new Pixels();

    public static IStreamProvider streamProvider = TextureProcessor::defaultStream;

    public static Consumer<Runnable> renderThreadExecutor = Runnable::run;

    public static BufferedImage postProcess(MultiResourceLocation multi)
    {
        BufferedImage image = process(multi);

        renderThreadExecutor.accept(() ->
            McLibEvents.MULTISKIN_PROCESSED.invoker().accept(
                new MultiskinProcessedEvent(multi, image)));

        return image;
    }

    public static BufferedImage process(MultiResourceLocation multi)
    {
        List<BufferedImage> images = new ArrayList<BufferedImage>();

        int w = 0;
        int h = 0;

        for (int i = 0; i < multi.children.size(); i++)
        {
            FilteredResourceLocation child = multi.children.get(i);
            BufferedImage image = null;

            try
            {
                InputStream stream = streamProvider.getStream(child.path);

                image = ImageIO.read(stream);

                w = Math.max(w, child.getWidth(image.getWidth()));
                h = Math.max(h, child.getHeight(image.getHeight()));
            }
            catch (Exception e)
            {
                LOGGER.warn("Multiskin child {} could not be resolved; the layer is skipped", child.path, e);
            }

            images.add(image);
        }

        if (w <= 0 || h <= 0)
        {
            LOGGER.warn("Multiskin {} resolved no children at all; compositing the 1x1 placeholder instead", multi);

            w = Math.max(w, 1);
            h = Math.max(h, 1);
        }

        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.getGraphics();

        for (int i = 0; i < multi.children.size(); i++)
        {
            BufferedImage child = images.get(i);

            if (child == null)
            {
                continue;
            }

            FilteredResourceLocation filter = multi.children.get(i);
            int iw = child.getWidth();
            int ih = child.getHeight();

            if (filter.scaleToLargest)
            {
                iw = w;
                ih = h;
            }
            else if (filter.scale != 0 && filter.scale > 0)
            {
                iw = (int) (iw * filter.scale);
                ih = (int) (ih * filter.scale);
            }

            if (iw > 0 && ih > 0)
            {
                if (filter.erase)
                {
                    processErase(image, child, filter, iw, ih);
                }
                else
                {
                    if (filter.color != 0xffffff || filter.pixelate > 1)
                    {
                        processImage(child, filter);
                    }

                    g.drawImage(child, filter.shiftX, filter.shiftY, iw, ih, null);
                }
            }
        }

        g.dispose();

        return image;
    }

    /**
     * Apply erasing
     */
    private static void processErase(BufferedImage image, BufferedImage child, FilteredResourceLocation filter, int iw, int ih)
    {
        BufferedImage mask = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        Graphics g2 = mask.getGraphics();

        g2.drawImage(child, filter.shiftX, filter.shiftY, iw, ih, null);
        g2.dispose();

        target.set(mask);
        pixels.set(image);

        for (int p = 0, c = target.getCount(); p < c; p++)
        {
            Color pixel = target.getColor(p);

            if (pixel.a > 0.999F)
            {
                pixel = pixels.getColor(p);
                pixel.a = 0;
                pixels.setColor(p, pixel);
            }
        }
    }

    /**
     * Apply filters
     */
    private static void processImage(BufferedImage child, FilteredResourceLocation frl)
    {
        pixels.set(child);

        Color filter = new Color().set(frl.color);
        Color pixel = new Color();

        for (int i = 0, c = pixels.getCount(); i < c; i++)
        {
            pixel.copy(pixels.getColor(i));

            if (pixels.hasAlpha())
            {
                if (pixel.a <= 0)
                {
                    continue;
                }
            }

            if (frl.pixelate > 1)
            {
                int x = pixels.toX(i);
                int y = pixels.toY(i);
                boolean origin = x % frl.pixelate == 0 && y % frl.pixelate == 0;

                x -= x % frl.pixelate;
                y -= y % frl.pixelate;

                pixel.copy(pixels.getColor(x, y));
                pixels.setColor(i, pixel);

                if (!origin)
                {
                    continue;
                }
            }

            pixel.r *= filter.r;
            pixel.g *= filter.g;
            pixel.b *= filter.b;
            pixel.a *= filter.a;
            pixels.setColor(i, pixel);
        }
    }

    public static InputStream defaultStream(ResourceLocation location) throws IOException
    {
        String domain = location.getResourceDomain();
        String path = VanillaTextureMoves.translate(domain, location.getResourcePath());

        InputStream stream = TextureProcessor.class.getResourceAsStream("/assets/" + domain + "/" + path);

        if (stream != null)
        {
            return stream;
        }

        return new FileInputStream(location.getResourcePath());
    }

    public interface IStreamProvider
    {
        public InputStream getStream(ResourceLocation location) throws IOException;
    }
}
