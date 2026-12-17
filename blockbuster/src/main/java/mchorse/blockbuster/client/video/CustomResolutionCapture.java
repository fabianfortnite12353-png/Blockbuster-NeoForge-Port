package mchorse.blockbuster.client.video;

import mchorse.blockbuster.client.compat.iris.IrisCompat;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BooleanSupplier;

public final class CustomResolutionCapture
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    public interface Swap
    {
        boolean prepare(int width, int height);

        /** Swap the capture target in for one world render. */
        void begin(int width, int height);

        /** Swap the client's framebuffer back and preview the capture. */
        void end();

        /** End of recording: restore the world sub-buffers and free the target. */
        void release();
    }

    public static Swap swap = new Swap()
    {
        @Override
        public boolean prepare(int width, int height)
        {
            return false;
        }

        @Override
        public void begin(int width, int height)
        {}

        @Override
        public void end()
        {}

        @Override
        public void release()
        {}
    };

    public static BooleanSupplier fabulousGraphics = CustomResolutionCapture::fabulousFromClient;

    private static boolean engaged;
    private static boolean insideWorldRender;
    private static boolean swapped;
    private static int width;
    private static int height;

    private CustomResolutionCapture()
    {}

    private static boolean fabulousFromClient()
    {
        return Minecraft.useShaderTransparency();
    }

    public static String blocker()
    {
        if (IrisCompat.isShaderPackInUse())
        {
            return "an Iris shader pack is in use";
        }

        if (fabulousGraphics.getAsBoolean())
        {
            return "Fabulous graphics is enabled";
        }

        return null;
    }

    public static boolean engage(int width, int height)
    {
        if (!swap.prepare(width, height))
        {
            return false;
        }

        CustomResolutionCapture.width = width;
        CustomResolutionCapture.height = height;
        engaged = true;

        return true;
    }

    /** End of recording: drop the swap and put the world sub-buffers back. */
    public static void disengage()
    {
        insideWorldRender = false;

        if (!engaged)
        {
            return;
        }

        engaged = false;

        try
        {
            if (swapped)
            {
                swapped = false;

                swap.end();
            }

            swap.release();
        }
        catch (Exception e)
        {
            LOGGER.warn("Failed to release the capture framebuffer", e);
        }
    }

    /** Whether a recording is running at a resolution other than the window's. */
    public static boolean isEngaged()
    {
        return engaged;
    }

    public static boolean isActive()
    {
        return engaged && insideWorldRender;
    }

    /** The capture width the window reports while {@link #isActive()}. */
    public static int width()
    {
        return width;
    }

    /** The capture height the window reports while {@link #isActive()}. */
    public static int height()
    {
        return height;
    }

    public static int scaled(int pixels, double scaleFactor)
    {
        if (scaleFactor <= 0)
        {
            return pixels;
        }

        int floor = (int) (pixels / scaleFactor);

        return pixels / scaleFactor > (double) floor ? floor + 1 : floor;
    }

    /** {@code GameRenderer.renderWorld} HEAD: turn the lie on and swap in. */
    public static void beginWorldRender()
    {
        if (!engaged)
        {
            return;
        }

        insideWorldRender = true;

        if (swapped)
        {
            swapped = false;

            swap.end();
        }

        swap.begin(width, height);
        swapped = true;
    }

    /** {@code GameRenderer.renderWorld} RETURN: swap back and turn the lie off. */
    public static void endWorldRender()
    {
        if (swapped)
        {
            swapped = false;

            swap.end();
        }

        insideWorldRender = false;
    }

    public static void reset()
    {
        engaged = false;
        insideWorldRender = false;
        swapped = false;
        width = 0;
        height = 0;
    }
}
