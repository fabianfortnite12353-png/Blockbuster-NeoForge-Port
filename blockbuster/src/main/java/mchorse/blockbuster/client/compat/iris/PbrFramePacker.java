package mchorse.blockbuster.client.compat.iris;

import java.awt.image.BufferedImage;
import java.util.Arrays;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.utils.mclib.GifFolder;

public final class PbrFramePacker
{
    /** Flat tangent-space normal, ARGB {@code (255, 127, 127, 255)}. */
    public static final int NORMAL_FILL = 0xFF7F7FFF;

    /** Fully rough / non-metal specular. Zero, not white. */
    public static final int SPECULAR_FILL = 0;

    public static final String NORMAL_SUFFIX = "_n.gif";
    public static final String SPECULAR_SUFFIX = "_s.gif";

    /** Segment indices into a packed array. */
    public static final int BASE = 0;
    public static final int NORMAL = 1;
    public static final int SPECULAR = 2;

    private static boolean warnedFrameCount;
    private static boolean warnedDimensions;

    private PbrFramePacker()
    {}

    public static String siblingPath(String filePath, String suffix)
    {
        if (filePath == null)
        {
            return suffix;
        }

        int cut = Math.max(0, filePath.length() - 4);

        return filePath.substring(0, cut) + suffix;
    }

    public static GifFolder normalSibling(GifFolder file)
    {
        return new GifFolder(siblingPath(file.getFilePath(), NORMAL_SUFFIX));
    }

    /** Resolve the {@code _s.gif} companion of a GIF skin. */
    public static GifFolder specularSibling(GifFolder file)
    {
        return new GifFolder(siblingPath(file.getFilePath(), SPECULAR_SUFFIX));
    }

    public static int[] packFrame(GifFolder file, int index)
    {
        if (file == null || !file.exists())
        {
            return null;
        }

        BufferedImage frame = siblingFrame(file, index);

        if (frame == null)
        {
            return null;
        }

        GifFolder normal = normalSibling(file);
        GifFolder specular = specularSibling(file);

        return pack(frame,
            normal.exists() ? siblingFrame(normal, index) : null,
            specular.exists() ? siblingFrame(specular, index) : null);
    }

    public static int[] pack(BufferedImage frame, BufferedImage normal, BufferedImage specular)
    {
        int width = frame.getWidth();
        int height = frame.getHeight();
        int pixels = width * height;
        int[] aint = new int[pixels * 3];

        frame.getRGB(0, 0, width, height, aint, 0, width);

        if (usable(normal, width, height))
        {
            normal.getRGB(0, 0, width, height, aint, pixels, width);
        }
        else
        {
            Arrays.fill(aint, pixels, pixels * 2, NORMAL_FILL);
        }

        if (usable(specular, width, height))
        {
            specular.getRGB(0, 0, width, height, aint, pixels * 2, width);
        }
        else
        {
            Arrays.fill(aint, pixels * 2, pixels * 3, SPECULAR_FILL);
        }

        return aint;
    }

    public static int[] segment(int[] packed, int segment, int width, int height)
    {
        int pixels = width * height;
        int[] out = new int[pixels];
        int from = pixels * segment;

        if (packed == null || packed.length < from + pixels)
        {
            Arrays.fill(out, segment == SPECULAR ? SPECULAR_FILL : segment == NORMAL ? NORMAL_FILL : 0);

            return out;
        }

        System.arraycopy(packed, from, out, 0, pixels);

        return out;
    }

    public static BufferedImage siblingFrame(GifFolder file, int index)
    {
        if (file == null || !file.exists())
        {
            return null;
        }

        int count = file.gif.getFrameCount();

        if (count <= 0)
        {
            return null;
        }

        int clamped = index < 0 ? 0 : (index >= count ? count - 1 : index);

        if (clamped != index && !warnedFrameCount)
        {
            Blockbuster.LOGGER.warn("A GIF companion map has fewer frames than its skin ({}: {} frames, asked for {}); clamping to the last frame.",
                file.getFilePath(), count, index);
            warnedFrameCount = true;
        }

        try
        {
            return file.gif.getFrame(clamped);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private static boolean usable(BufferedImage image, int width, int height)
    {
        if (image == null)
        {
            return false;
        }

        if (image.getWidth() < width || image.getHeight() < height)
        {
            if (!warnedDimensions)
            {
                Blockbuster.LOGGER.warn("A GIF companion map is smaller ({}x{}) than its skin ({}x{}); using the flat default instead.",
                    image.getWidth(), image.getHeight(), width, height);
                warnedDimensions = true;
            }

            return false;
        }

        return true;
    }

    /** Test-only: drop the one-time warning latches. */
    public static void resetWarnings()
    {
        warnedFrameCount = false;
        warnedDimensions = false;
    }
}
