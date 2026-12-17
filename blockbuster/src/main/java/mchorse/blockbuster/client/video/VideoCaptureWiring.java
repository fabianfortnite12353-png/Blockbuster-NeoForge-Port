package mchorse.blockbuster.client.video;

import mchorse.blockbuster.client.compat.iris.IrisCompat;
import mchorse.blockbuster.fabric.ClientPlayConnectionEvents;
import mchorse.blockbuster.fabric.WorldRenderEvents;
import net.minecraft.client.Minecraft;

public final class VideoCaptureWiring
{
    /** The live capture controller (kept addressable for the debug overlay/tests). */
    public static final VideoCapture CAPTURE = new VideoCapture();

    /** Minema F4 / Shift+F4 capture keybind (installed with the rest of the pipeline). */
    public static final VideoCaptureKeyHandler KEYS = new VideoCaptureKeyHandler();

    private static boolean installed;

    private VideoCaptureWiring()
    {}

    /** Whether {@link #install()} has already run (the hooks register once). */
    public static boolean isInstalled()
    {
        return installed;
    }

    public static void install()
    {
        MinemaBackend.capture = CAPTURE;
        MinemaBackend.audioResolver = SceneAudioTracker::resolve;

        CustomResolutionCapture.swap = new CaptureFramebuffer(Minecraft.getInstance());

        ShaderPackVideoCompat.shaderPack = IrisCompat::isShaderPackInUse;

        if (installed)
        {
            return;
        }

        installed = true;

        /* Minema F4 toggle + Shift+F4 configuration screen. */
        KEYS.register();

        WorldRenderEvents.LAST.register(context -> CAPTURE.onFrame());

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
        {
            CAPTURE.abort();
            SceneAudioTracker.reset();
        });
    }

    public static void onWorldRenderEnd()
    {
        CAPTURE.onWorldRenderEnd();
        ScreenshotCapture.captureWorldFrameAt(ShaderPackVideoCompat.Readback.AFTER_WORLD_RENDER);
    }
}
