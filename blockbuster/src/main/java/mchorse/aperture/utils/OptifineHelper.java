package mchorse.aperture.utils;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import mchorse.blockbuster.client.compat.iris.IrisCompat;
import net.minecraft.client.Minecraft;

public class OptifineHelper
{
    public static final boolean shaderpackSupported = IrisCompat.isLoaded();

    public static DoubleSupplier fovEffectScale;

    public static BooleanSupplier zoomProvider;

    private OptifineHelper()
    {}

    public static boolean isShaderLoaded()
    {
        return IrisCompat.isShaderPackInUse();
    }

    public static boolean isZooming()
    {
        BooleanSupplier provider = zoomProvider;

        return provider != null && provider.getAsBoolean();
    }

    public static boolean dynamicFov()
    {
        try
        {
            DoubleSupplier seam = fovEffectScale;

            if (seam != null)
            {
                return seam.getAsDouble() > 0;
            }

            Minecraft mc = Minecraft.getInstance();

            return mc.options.fovEffectScale().get() > 0;
        }
        catch (Throwable t)
        {}

        return true; //default minecraft value is true
    }

    public static boolean isFogFast()
    {
        return false;
    }

    public static boolean isFogFancy()
    {
        return true;
    }

    /** Test-only: drop both seams. */
    public static void reset()
    {
        fovEffectScale = null;
        zoomProvider = null;
    }
}
