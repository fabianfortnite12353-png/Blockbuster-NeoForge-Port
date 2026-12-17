package mchorse.aperture.client;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraUtils;
import mchorse.aperture.client.gui.GuiCameraEditor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.ArrayList;
import java.util.List;

public class RenderingHandler
{
    public static final float DEFAULT_ASPECT = 16F / 9F;

    public static final int LETTERBOX_COLOR = 0xff000000;

    public static final String DEBUG_TICKS_PREFIX = "Camera ticks ";

    /* ---------------------------------------------------------------- gates */

    public static boolean isCameraEditorOpen()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc != null && mc.screen instanceof GuiCameraEditor;
    }

    public static boolean shouldHideChat()
    {
        return shouldHideChat(Aperture.editorHideChat.get(), isCameraEditorOpen());
    }

    public static boolean shouldHideChat(boolean hideChat, boolean editorOpen)
    {
        return hideChat && editorOpen;
    }

    public static boolean shouldHideDebugHud()
    {
        return isCameraEditorOpen();
    }

    public static String debugTickLine()
    {
        return debugTickLine(ClientProxy.runner.isRunning(), ClientProxy.runner.ticks);
    }

    public static String debugTickLine(boolean running, long ticks)
    {
        return running ? DEBUG_TICKS_PREFIX + ticks : null;
    }

    public static boolean shouldDrawLetterbox(boolean letterbox, boolean editorOpen, boolean running)
    {
        return letterbox && (editorOpen || running);
    }

    public static float letterboxAspect(boolean editorOpen, float editorAspect, String configured)
    {
        return editorOpen ? editorAspect : CameraUtils.parseAspectRation(configured, DEFAULT_ASPECT);
    }

    /* ------------------------------------------------------------ rect math */

    public static List<int[]> letterboxRects(int screenW, int screenH, float aspectRatio)
    {
        List<int[]> rects = new ArrayList<int[]>();

        if (aspectRatio > 0)
        {
            int width = (int) (aspectRatio * screenH);

            if (width != screenW)
            {
                if (width < screenW)
                {
                    /* Horizontal bars */
                    int w = (screenW - width) / 2;

                    rects.add(new int[] {0, 0, w, screenH});
                    rects.add(new int[] {screenW - w, 0, screenW, screenH});
                }
                else
                {
                    /* Vertical bars */
                    int h = (int) (screenH - (1F / aspectRatio * screenW)) / 2;

                    rects.add(new int[] {0, 0, screenW, h});
                    rects.add(new int[] {0, screenH - h, screenW, screenH});
                }
            }
        }

        return rects;
    }

    /* ---------------------------------------------------------------- draws */

    public static void drawLetterbox(GuiGraphics context)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getWindow() == null)
        {
            return;
        }

        boolean editorOpen = isCameraEditorOpen();

        if (!shouldDrawLetterbox(Aperture.editorLetterbox.get(), editorOpen, ClientProxy.runner.isRunning()))
        {
            return;
        }

        float aspect = letterboxAspect(editorOpen, editorOpen ? ((GuiCameraEditor) mc.screen).aspectRatio : DEFAULT_ASPECT, Aperture.editorLetterboxAspect.get());

        for (int[] rect : letterboxRects(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), aspect))
        {
            context.fill(rect[0], rect[1], rect[2], rect[3], LETTERBOX_COLOR);
        }
    }
}
