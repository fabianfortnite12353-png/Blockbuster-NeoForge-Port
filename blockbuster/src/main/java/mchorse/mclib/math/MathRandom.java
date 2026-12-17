package mchorse.mclib.math;

import java.util.function.DoubleSupplier;

public final class MathRandom
{
    private static DoubleSupplier supplier = Math::random;

    private MathRandom()
    {}

    public static double nextDouble()
    {
        return supplier.getAsDouble();
    }

    public static void set(DoubleSupplier newSupplier)
    {
        supplier = newSupplier == null ? Math::random : newSupplier;
    }

    public static void reset()
    {
        supplier = Math::random;
    }
}
