package mchorse.blockbuster.client.compat.iris;

import java.util.List;

public final class IrisShaderOptions
{
    private IrisShaderOptions()
    {}

    /** Phase one of option discovery. No-op without Iris support. */
    public static void captureOptions(Object options)
    {}

    /** Phase two of option discovery. No-op without Iris support. */
    public static void refineOptionMetadata()
    {}

    /** Append custom uniforms to the pipeline list. No-op without Iris support. */
    @SuppressWarnings({"rawtypes"})
    public static void addUniforms(List list)
    {}

    /** The loaded pack's name; always {@code null} without Iris support. */
    public static String currentPackName()
    {
        return null;
    }
}
