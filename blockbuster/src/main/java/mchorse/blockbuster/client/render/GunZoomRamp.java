package mchorse.blockbuster.client.render;

public final class GunZoomRamp
{
    /** Zoom-in ramp progress, 0..1. */
    public static float ZOOM_TIME;

    /** Zoom-out ramp progress, 0..1. */
    public static float UN_ZOOM_TIME;

    public static boolean onZoom = true;

    private GunZoomRamp()
    {}

    @FunctionalInterface
    public interface EdgeSender
    {
        void send(boolean zoomOn);
    }

    public static void advance(boolean keyDown, float partialTick, EdgeSender sender)
    {
        boolean zoomed = onZoom;

        if (keyDown)
        {
            onZoom = true;
            ZOOM_TIME = Math.min(ZOOM_TIME + partialTick * 0.1F, 1);
            UN_ZOOM_TIME = Math.max(UN_ZOOM_TIME - partialTick * 0.2F, 0);

            if (!zoomed && sender != null)
            {
                sender.send(true);
            }
        }
        else
        {
            onZoom = false;
            ZOOM_TIME = Math.max(ZOOM_TIME - partialTick * 0.1F, 0);
            UN_ZOOM_TIME = Math.min(UN_ZOOM_TIME + partialTick * 0.2F, 1);

            if (zoomed && sender != null)
            {
                sender.send(false);
            }
        }
    }

    public static double zoomedFov(double baseFov, float zoomTime, float zoomFactor)
    {
        return baseFov - baseFov * zoomTime * zoomFactor;
    }

    public static double zoomedSensitivity(double baseSensitivity, float mouseZoom)
    {
        return baseSensitivity * mouseZoom - 0.3F;
    }

    /** Reset the static ramp state (used by tests and on world unload). */
    public static void reset()
    {
        ZOOM_TIME = 0;
        UN_ZOOM_TIME = 0;
        onZoom = true;
    }
}
