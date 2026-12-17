package mchorse.blockbuster.client.watchdog;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.ActorsPack;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.blockbuster.utils.watchdog.SkinWatcher;
import mchorse.blockbuster.utils.watchdog.TextureReloader;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class SkinWatcherClient
{
    private static final List<String> TEXTURE_EXTENSIONS = Arrays.asList(".png", ".gif", ".jpg", ".jpeg");

    private static final List<String> MODEL_EXTENSIONS = Arrays.asList(".json", ".obj", ".mtl", ".vox");

    private static SkinWatcher watcher;

    private SkinWatcherClient()
    {}

    public static net.minecraft.resources.ResourceLocation pathToId(Path path)
    {
        if (path == null)
        {
            return null;
        }

        try
        {
            Path file = path.toAbsolutePath().normalize();
            List<File> folders = ActorsPack.folders.get();

            if (folders == null)
            {
                return null;
            }

            for (File folder : folders)
            {
                if (folder == null)
                {
                    continue;
                }

                Path root = folder.toPath().toAbsolutePath().normalize();

                if (file.equals(root) || !file.startsWith(root))
                {
                    continue;
                }

                String relative = root.relativize(file).toString().replace(File.separatorChar, '/');

                if (relative.isEmpty())
                {
                    continue;
                }

                return new ResourceLocation(ActorsPack.DOMAIN, relative).toIdentifier();
            }
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to map the changed file {} into the b.a namespace", path, e);
        }

        return null;
    }

    public static synchronized SkinWatcher start()
    {
        if (!isEnabled())
        {
            return null;
        }

        if (watcher != null && watcher.isRunning())
        {
            return watcher;
        }

        watcher = new SkinWatcher(
            Arrays.asList(BlockbusterPaths.models(), BlockbusterPaths.skins()),
            SkinWatcherClient::onChanged);

        watcher.start();

        Blockbuster.LOGGER.info("Blockbuster skin file watcher started (general.watch_files enabled)");

        return watcher;
    }

    public static synchronized void stop()
    {
        if (watcher != null)
        {
            watcher.stop();
            watcher = null;
        }
    }

    public static boolean isEnabled()
    {
        return Blockbuster.watchFiles != null && Blockbuster.watchFiles.get();
    }

    private static void onChanged(Set<Path> changed)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null)
        {
            return;
        }

        mc.execute(() -> apply(changed));
    }

    static void apply(Collection<Path> changed)
    {
        if (changed == null || changed.isEmpty())
        {
            return;
        }

        List<Path> textures = new ArrayList<Path>();
        boolean pack = false;

        for (Path path : changed)
        {
            String name = name(path);

            if (matches(name, TEXTURE_EXTENSIONS))
            {
                textures.add(path);
            }
            else if (matches(name, MODEL_EXTENSIONS))
            {
                pack = true;
            }
        }

        if (!textures.isEmpty())
        {
            TextureReloader.reloadPaths(textures, SkinWatcherClient::pathToId);
        }

        if (pack)
        {
            TextureReloader.reloadAll();
        }
    }

    private static String name(Path path)
    {
        Path name = path == null ? null : path.getFileName();

        return name == null ? "" : name.toString().toLowerCase(Locale.ROOT);
    }

    private static boolean matches(String name, List<String> extensions)
    {
        for (String extension : extensions)
        {
            if (name.endsWith(extension))
            {
                return true;
            }
        }

        return false;
    }
}
