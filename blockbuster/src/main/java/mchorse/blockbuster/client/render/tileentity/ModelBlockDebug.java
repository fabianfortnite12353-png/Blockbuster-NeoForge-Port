package mchorse.blockbuster.client.render.tileentity;

public final class ModelBlockDebug
{
    /** Distance threshold above which the connecting beam is drawn. */
    public static final double BEAM_THRESHOLD = 0.1;

    private ModelBlockDebug()
    {}

    public static float[] statusColor(boolean enabled, boolean errorRendering)
    {
        float r = enabled ? 0F : 1F;
        float g = enabled ? 0.5F : 0.85F;
        float b = enabled ? 1F : 0F;

        if (errorRendering)
        {
            r = 1F;
            g = b = 0F;
        }

        return new float[] {r, g, b};
    }

    /** Straight-line distance from the block centre to the settings offset. */
    public static double distance(float x, float y, float z)
    {
        return Math.sqrt((double) x * x + (double) y * y + (double) z * z);
    }

    /** Whether the connecting beam is drawn (offset distance &gt; 0.1). */
    public static boolean shouldDrawBeam(float x, float y, float z)
    {
        return distance(x, y, z) > BEAM_THRESHOLD;
    }

    /** Horizontal component of the offset ({@code sqrt(x² + z²)}). */
    public static double horizontalDistance(float x, float z)
    {
        return Math.sqrt((double) x * x + (double) z * z);
    }

    public static double beamYaw(float x, float z)
    {
        return 180 - Math.atan2(z, x) * 180 / Math.PI + 90;
    }

    public static double beamPitch(float x, float y, float z)
    {
        return Math.atan2(y, horizontalDistance(x, z)) * 180 / Math.PI;
    }
}
