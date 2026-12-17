package mchorse.aperture.utils.mclib;

import java.util.function.BooleanSupplier;

import mchorse.mclib.config.values.ValueGUI;

public class ValueShaderOption extends ValueGUI
{
    public static BooleanSupplier shaderLoaded = () -> false;

    public static Runnable reloadShaders = () -> {};

    public ValueShaderOption(String id)
    {
        super(id);
    }

    public static void reload()
    {
        if (shaderLoaded.getAsBoolean())
        {
            reloadShaders.run();
        }
    }

    /** Test-only: drop both seams back to the shipped defaults. */
    public static void resetSeams()
    {
        shaderLoaded = () -> false;
        reloadShaders = () -> {};
    }
}
