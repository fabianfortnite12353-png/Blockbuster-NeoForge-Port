package mchorse.blockbuster;

import mchorse.blockbuster.api.ModelHandler;
import mchorse.blockbuster.api.ModelPack;
import mchorse.blockbuster.recording.RecordManager;
import mchorse.blockbuster.recording.capturing.DamageControlManager;
import mchorse.blockbuster.recording.scene.SceneManager;
import mchorse.blockbuster.utils.BlockbusterPaths;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Path;

public class CommonProxy
{
    public static RecordManager manager = new RecordManager();

    public static SceneManager scenes = new SceneManager();

    public static DamageControlManager damage = new DamageControlManager();

    public static MinecraftServer server;

    public static ModelPack pack;

    public static ModelHandler models;

    public static void loadModels(boolean force)
    {
        if (pack == null)
        {
            pack = new ModelPack();
        }

        if (models == null)
        {
            models = new ModelHandler();
        }

        models.loadModels(pack, force);
    }

    public static Path saveRootOverride;

    public static Path saveRoot()
    {
        if (saveRootOverride != null)
        {
            return saveRootOverride;
        }

        return server == null ? null : BlockbusterPaths.worldRoot(server);
    }
}
