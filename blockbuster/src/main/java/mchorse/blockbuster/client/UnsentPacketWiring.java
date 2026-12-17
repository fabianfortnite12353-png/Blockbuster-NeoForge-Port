package mchorse.blockbuster.client;

import mchorse.blockbuster.events.GunShootHandler;
import mchorse.blockbuster.recording.capturing.FrameHandler;

public class UnsentPacketWiring
{
    private static boolean installed;

    public static void install()
    {
        if (installed)
        {
            return;
        }

        installed = true;

        GunShootHandler.install();
        FrameHandler.install();
    }

    public static boolean isInstalled()
    {
        return installed;
    }
}
