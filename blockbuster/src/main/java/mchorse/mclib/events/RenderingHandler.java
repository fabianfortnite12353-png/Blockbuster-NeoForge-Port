package mchorse.mclib.events;

public class RenderingHandler
{
    private static volatile boolean isMinecraftRendering;

    public static boolean isMinecraftRendering()
    {
        return isMinecraftRendering;
    }

    public static void setRendering(boolean rendering)
    {
        isMinecraftRendering = rendering;
    }
}
