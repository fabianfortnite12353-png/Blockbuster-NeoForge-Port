package mchorse.blockbuster.client.video;

import mchorse.blockbuster.Blockbuster;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class ScreenshotCapture
{
    /** Sub-folder under the vanilla {@code screenshots/} dir for alpha stills. */
    public static final String SUBFOLDER = "blockbuster";

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");

    private static final AtomicBoolean WORLD_REQUEST = new AtomicBoolean(false);

    private static final AtomicReference<Consumer<File>> WORLD_NOTIFIER =
        new AtomicReference<>();

    /** Queue a one-frame world capture for the next rendered frame. */
    public static void requestWorldCapture()
    {
        requestWorldCapture(null);
    }

    public static void requestWorldCapture(Consumer<File> onWritten)
    {
        if (!ScreenshotConfig.transparent())
        {
            return;
        }

        WORLD_NOTIFIER.set(onWritten);
        WORLD_REQUEST.set(true);
    }

    /** True at most once per {@link #requestWorldCapture()} (clears the flag). */
    public static boolean consumeWorldRequest()
    {
        return WORLD_REQUEST.getAndSet(false);
    }

    /** Whether a world capture is pending (does not clear the flag). */
    public static boolean isWorldRequestPending()
    {
        return WORLD_REQUEST.get();
    }

    public static void captureWorldFrameAt(ShaderPackVideoCompat.Readback point)
    {
        if (!ShaderPackVideoCompat.readbackAt(point))
        {
            return;
        }

        if (!consumeWorldRequest())
        {
            return;
        }

        warnIfAlphaIsMeaningless();
        captureWorldFrame();
    }

    /** One-shot latch for {@link #warnIfAlphaIsMeaningless()}. */
    private static boolean warnedAlpha;

    static void warnIfAlphaIsMeaningless()
    {
        if (ShaderPackVideoCompat.isAlphaMeaningful() || warnedAlpha)
        {
            return;
        }

        warnedAlpha = true;

        Blockbuster.LOGGER.warn(
            "Transparent screenshot taken while a shader pack is in use - the pack's final program writes the "
                + "alpha channel and the green-screen sky is disabled under a pack, so this PNG will be opaque.");
    }

    public static void resetWarnings()
    {
        warnedAlpha = false;
    }

    /** Current wall-clock timestamp in the shared recorder format. */
    public static String timestamp()
    {
        return DATE_FORMAT.format(new Date());
    }

    public static String sanitizeModelName(String name)
    {
        if (name == null)
        {
            return "model";
        }

        String cleaned = name.trim().replaceAll("[\\\\/:*?\"<>|\\s]+", "_");

        /* Trim leading/trailing separators the collapse may have produced. */
        cleaned = cleaned.replaceAll("^_+|_+$", "");

        return cleaned.isEmpty() ? "model" : cleaned;
    }

    public static File resolveFile(File dir, String prefix, String base)
    {
        String head = (prefix == null ? "" : prefix) + base;
        int i = 1;

        while (true)
        {
            File file = new File(dir, head + (i == 1 ? "" : "_" + i) + ".png");

            if (!file.exists())
            {
                return file;
            }

            i++;
        }
    }

    /** {@code <dir>/<timestamp>.png} (deduplicated) for a world capture. */
    public static File worldFile(File dir)
    {
        dir.mkdirs();

        return resolveFile(dir, "", timestamp());
    }

    /** {@code <dir>/<model>_<timestamp>.png} (deduplicated) for an editor capture. */
    public static File modelFile(File dir, String modelName)
    {
        dir.mkdirs();

        return resolveFile(dir, sanitizeModelName(modelName) + "_", timestamp());
    }

    public static File getScreenshotsDir()
    {
        String path = ScreenshotConfig.exportPath();

        if (path != null && !path.trim().isEmpty())
        {
            return new File(path.trim());
        }

        Minecraft mc = Minecraft.getInstance();
        File run = mc != null ? mc.gameDirectory : new File(".");

        return new File(new File(run, "screenshots"), SUBFOLDER);
    }

    public static void encodeAndWrite(ByteBuffer rgba, int width, int height, File destination)
    {
        encodeAndWrite(rgba, width, height, destination, null);
    }

    public static void encodeAndWrite(ByteBuffer rgba, int width, int height, File destination,
        Consumer<File> onWritten)
    {
        final int[] pixels = mchorse.mclib.client.ScreenshotCapture.rgbaToArgbFlipped(rgba, width, height);

        Util.ioPool().execute(() ->
        {
            try
            {
                mchorse.mclib.client.ScreenshotCapture.writePng(pixels, width, height, destination);

                if (onWritten != null)
                {
                    onWritten.accept(destination);
                }
            }
            catch (IOException e)
            {
                Blockbuster.LOGGER.error("Failed to write transparent screenshot {}", destination, e);
            }
        });
    }

    public static void captureWorldFrame(File destination)
    {
        captureWorldFrame(destination, null);
    }

    public static void captureWorldFrame(File destination, Consumer<File> onWritten)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getMainRenderTarget() == null)
        {
            return;
        }

        RenderTarget framebuffer = mc.getMainRenderTarget();
        int width = framebuffer.width;
        int height = framebuffer.height;

        if (width <= 0 || height <= 0)
        {
            return;
        }

        ByteBuffer buffer = ByteBuffer.allocateDirect(width * height * 4);

        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, framebuffer.getColorTextureId());
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);

        encodeAndWrite(buffer, width, height, destination, onWritten);
    }

    public static void captureWorldFrame()
    {
        captureWorldFrame(worldFile(getScreenshotsDir()), WORLD_NOTIFIER.getAndSet(null));
    }

    public static void captureModel(int width, int height, Runnable draw, String modelName)
    {
        File destination = modelFile(getScreenshotsDir(), modelName);

        mchorse.mclib.client.ScreenshotCapture.capture(width, height, draw, destination);
    }
}
