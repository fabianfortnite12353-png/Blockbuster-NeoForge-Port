package mchorse.blockbuster.client.video;

public final class CaptureClock
{
    public static final int NOT_CAPTURING = -1;

    private static volatile CaptureTiming timing;

    private static boolean canRender;

    private CaptureClock()
    {}

    public static void start(int fps, int heldFrames, int motionBlurLevel)
    {
        timing = new CaptureTiming(fps, heldFrames, motionBlurLevel);
        canRender = false;
    }

    public static void stop()
    {
        timing = null;
        canRender = true;
    }

    /** Whether fixed-timestep playback is currently driving the render clock. */
    public static boolean isActive()
    {
        return timing != null;
    }

    /** The active timing core, or {@code null} when not recording. */
    public static CaptureTiming timing()
    {
        return timing;
    }

    public static boolean canRender()
    {
        return canRender;
    }

    public static CaptureTiming.Decision tick()
    {
        if (timing == null)
        {
            return null;
        }

        CaptureTiming.Decision decision = timing.tick();

        canRender = decision.canRender;

        return decision;
    }

    public static int claimServerTicks()
    {
        CaptureTiming current = timing;

        if (current == null)
        {
            return NOT_CAPTURING;
        }

        return current.claimServerTicks();
    }
}
