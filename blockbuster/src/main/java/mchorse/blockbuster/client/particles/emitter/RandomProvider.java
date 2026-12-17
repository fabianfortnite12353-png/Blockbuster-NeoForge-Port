package mchorse.blockbuster.client.particles.emitter;

import java.util.function.DoubleSupplier;

public final class RandomProvider
{
    private static DoubleSupplier supplier = Math::random;

    private RandomProvider()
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
