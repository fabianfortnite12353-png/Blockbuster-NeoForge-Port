package mchorse.aperture;

import mchorse.aperture.camera.CameraControl;
import mchorse.aperture.camera.CameraRenderer;
import mchorse.aperture.camera.CameraRunner;
import mchorse.aperture.camera.CurveManager;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.aperture.events.CameraEditorCallbacks;
import mchorse.mclib.utils.OpHelper;
import mchorse.blockbuster.fabric.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import java.io.File;

public class ClientProxy
{
    public static boolean server = false;

    public static CameraEditorCallbacks EVENT_BUS = new CameraEditorCallbacks();

    /* Camera stuff */
    public static CameraRenderer renderer = new CameraRenderer();
    public static CameraControl control = new CameraControl();
    public static CameraRunner runner = new CameraRunner();

    public static CurveManager curveManager = new CurveManager();

    public static GuiCameraEditor cameraEditor;

    /* Files */
    public static File config = FabricLoader.getInstance().getConfigDir().resolve("aperture").toFile();
    public static File cameras = new File(config, "cameras");

    public static void load()
    {
        renderer.smooth.enabled = Aperture.smooth;
        renderer.smooth.fricX = Aperture.smoothFricX;
        renderer.smooth.fricY = Aperture.smoothFricY;

        renderer.roll.friction = Aperture.rollFriction;
        renderer.roll.factor = Aperture.rollFactor;

        renderer.fov.friction = Aperture.fovFriction;
        renderer.fov.factor = Aperture.fovFactor;
    }

    /**
     * Get the camera editor GUI (lazily creating it)
     */
    public static GuiCameraEditor getCameraEditor()
    {
        if (cameraEditor == null)
        {
            cameraEditor = new GuiCameraEditor(Minecraft.getInstance(), runner);
        }

        return cameraEditor;
    }

    /**
     * Open the camera editor
     */
    public static GuiCameraEditor openCameraEditor()
    {
        Minecraft mc = Minecraft.getInstance();
        GuiCameraEditor editor = ClientProxy.getCameraEditor();

        editor.updateCameraEditor(mc.player);
        mc.player.setDeltaMovement(0, 0, 0);
        mc.setScreen(editor);

        return editor;
    }

    public static boolean canUseCameraEditor()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.player == null)
        {
            return false;
        }

        return mc.hasSingleplayerServer() || Aperture.opCameraEditor.get() || OpHelper.isPlayerOp();
    }

    public static File getClientCameras()
    {
        Minecraft mc = Minecraft.getInstance();
        ServerData data = mc == null ? null : mc.getCurrentServer();

        File file = null;

        if (data != null)
        {
            file = new File(cameras, sanitizeServerIP(data.ip));
        }
        else if (mc != null && mc.hasSingleplayerServer() && mc.getSingleplayerServer() != null)
        {
            /* I probably should've used getFolderName() in the beginning ... */
            file = new File(cameras, sanitizeWorldName(mc.getSingleplayerServer().getWorldData().getLevelName()));
        }

        if (file != null)
        {
            file.mkdirs();
        }

        return file;
    }

    public static String sanitizeServerIP(String serverIP)
    {
        return serverIP.replaceAll(":[\\w]{1,5}$", "").replaceAll("[^\\w\\d_\\- ]", "_");
    }

    public static String sanitizeWorldName(String worldName)
    {
        return worldName.replaceAll("[^\\w\\d_\\- ]", "_");
    }
}
