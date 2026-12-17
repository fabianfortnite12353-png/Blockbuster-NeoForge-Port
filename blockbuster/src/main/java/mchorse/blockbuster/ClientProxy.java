package mchorse.blockbuster;

import java.util.function.BooleanSupplier;
import mchorse.blockbuster.api.StructureReloader;
import mchorse.blockbuster.audio.AudioLibrary;
import mchorse.blockbuster.client.gui.RecordingOverlayState;
import mchorse.blockbuster.client.particles.BedrockLibrary;
import mchorse.blockbuster.recording.RecordManager;
import mchorse.blockbuster.utils.mclib.BlockbusterJarTree;
import mchorse.blockbuster.utils.mclib.BlockbusterTree;
import mchorse.mclib.utils.files.entries.FolderEntry;
import net.minecraft.client.Minecraft;

public class ClientProxy
{
    public static RecordManager manager = new RecordManager();

    public static RecordingOverlayState recordingOverlay = new RecordingOverlayState();

    public static AudioLibrary audio;

    public static BedrockLibrary particles;

    public static BlockbusterTree tree;

    public static BlockbusterJarTree jarTree;

    public static BooleanSupplier clientPlayerPresent = ClientProxy::hasClientPlayer;

    private static boolean hasClientPlayer()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc != null && mc.player != null;
    }

    public static void onResourceReload()
    {
        if (audio != null)
        {
            audio.reset();
        }

        if (clientPlayerPresent.getAsBoolean())
        {
            StructureReloader.reload();
        }
    }

    public static FolderEntry skins(String path)
    {
        return tree == null ? null : tree.getByPath(path, null);
    }
}
