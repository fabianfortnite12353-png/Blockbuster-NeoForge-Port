package mchorse.blockbuster.client.video;

import mchorse.blockbuster.client.compat.iris.IrisCompat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class ShaderPackVideoCompat
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    public enum Readback
    {
        WORLD_RENDER_LAST,

        AFTER_WORLD_RENDER
    }

    public static BooleanSupplier shaderPack = IrisCompat::isShaderPackInUse;

    /** One-shot latches, so a per-frame decision cannot spam the log. */
    private static boolean warnedChroma;
    private static boolean warnedReadback;

    private ShaderPackVideoCompat()
    {}

    /** Whether a shader pack currently owns the render pipeline. */
    public static boolean isShaderPackInUse()
    {
        try
        {
            return shaderPack.getAsBoolean();
        }
        catch (Throwable t)
        {
            return false;
        }
    }

    public static Readback readback()
    {
        return isShaderPackInUse() ? Readback.AFTER_WORLD_RENDER : Readback.WORLD_RENDER_LAST;
    }

    public static boolean readbackAt(Readback point)
    {
        boolean here = readback() == point;

        if (here && point == Readback.AFTER_WORLD_RENDER && !warnedReadback)
        {
            warnedReadback = true;

            LOGGER.info("A shader pack is in use - capturing after the world render (post-composite) "
                + "instead of at WorldRenderEvents.LAST, which would record an unshaded frame");
        }

        return here;
    }

    public static boolean isChromaSkyAvailable()
    {
        if (!isShaderPackInUse())
        {
            return true;
        }

        if (!warnedChroma)
        {
            warnedChroma = true;

            LOGGER.warn("green_screen_sky is enabled but a shader pack owns sky rendering - the chroma sky is "
                + "disabled for this session. The pack draws its sky in its deferred/composite programs, so the "
                + "flat colour would be overwritten (and the clear would flood the pack's gbuffers). "
                + "Disable the shader pack to record a green screen.");
        }

        return false;
    }

    public static boolean isAlphaMeaningful()
    {
        return !isShaderPackInUse();
    }

    public static List<String> degradations(boolean packInUse, boolean alphaRequested, boolean chromaRequested)
    {
        List<String> out = new ArrayList<>();

        if (!packInUse)
        {
            return out;
        }

        out.add("a shader pack is in use: frames are captured after the pack's composite pass "
            + "(the held item/hand is inside that frame, and a custom capture resolution stays unavailable)");

        if (chromaRequested)
        {
            out.add("green_screen_sky is on but the shader pack draws its own sky - the chroma sky is disabled "
                + "and the recording will NOT be keyable");
        }

        if (alphaRequested)
        {
            out.add("video.alpha is on but the shader pack's final program writes the alpha channel - "
                + "the captured alpha will be opaque");
        }

        return out;
    }

    /** Live overload of {@link #degradations(boolean, boolean, boolean)}. */
    public static List<String> degradations(boolean alphaRequested, boolean chromaRequested)
    {
        return degradations(isShaderPackInUse(), alphaRequested, chromaRequested);
    }

    public static void reportAtRecordStart(boolean alphaRequested, boolean chromaRequested)
    {
        for (String line : degradations(alphaRequested, chromaRequested))
        {
            LOGGER.warn("Shader-pack video compatibility - {}", line);
        }
    }

    public static void reset()
    {
        shaderPack = IrisCompat::isShaderPackInUse;
        warnedChroma = false;
        warnedReadback = false;
    }
}
