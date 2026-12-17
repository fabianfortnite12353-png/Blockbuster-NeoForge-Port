package mchorse.blockbuster.utils.watchdog;

import mchorse.blockbuster.Blockbuster;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.Path;
import java.util.Collection;
import java.util.function.Function;

public final class TextureReloader
{
    /** A reload action for a single texture identifier. */
    @FunctionalInterface
    public interface ReloadHandler
    {
        void reload(ResourceLocation id);
    }

    public static final ReloadHandler NOOP = id -> {};

    /** {@link #NOOP}'s counterpart for the {@link #reloadAll()} slot. */
    public static final Runnable NOOP_ALL = () -> {};

    private static ReloadHandler textureHandler = NOOP;

    private static ReloadHandler gifHandler = NOOP;

    private static ReloadHandler multiskinHandler = NOOP;

    private static Runnable reloadAllHandler = NOOP_ALL;

    private TextureReloader()
    {}

    /* Handler installation (called from client-side subsystem init) */

    public static void setTextureHandler(ReloadHandler handler)
    {
        textureHandler = handler == null ? NOOP : handler;
    }

    public static void setGifHandler(ReloadHandler handler)
    {
        gifHandler = handler == null ? NOOP : handler;
    }

    public static void setMultiskinHandler(ReloadHandler handler)
    {
        multiskinHandler = handler == null ? NOOP : handler;
    }

    public static void setReloadAllHandler(Runnable handler)
    {
        reloadAllHandler = handler == null ? NOOP_ALL : handler;
    }

    public static ReloadHandler getTextureHandler()
    {
        return textureHandler;
    }

    public static ReloadHandler getGifHandler()
    {
        return gifHandler;
    }

    public static ReloadHandler getMultiskinHandler()
    {
        return multiskinHandler;
    }

    public static Runnable getReloadAllHandler()
    {
        return reloadAllHandler;
    }

    public static boolean isInstalled()
    {
        return textureHandler != NOOP
            && gifHandler != NOOP
            && multiskinHandler != NOOP
            && reloadAllHandler != NOOP_ALL;
    }

    /** Test/teardown helper: drop every installed handler back to a no-op. */
    public static void resetHandlers()
    {
        textureHandler = NOOP;
        gifHandler = NOOP;
        multiskinHandler = NOOP;
        reloadAllHandler = NOOP_ALL;
    }

    /* Reload entry points */

    public static void reload(ResourceLocation id)
    {
        if (id == null)
        {
            return;
        }

        String path = id.getPath().toLowerCase();

        if (path.endsWith(".gif"))
        {
            run(() -> gifHandler.reload(id), id);
        }
        else
        {
            run(() -> textureHandler.reload(id), id);
        }

        run(() -> multiskinHandler.reload(id), id);
    }

    public static void reloadPaths(Collection<Path> paths, Function<Path, ResourceLocation> mapper)
    {
        if (paths == null || mapper == null)
        {
            return;
        }

        for (Path path : paths)
        {
            ResourceLocation id = null;

            try
            {
                id = mapper.apply(path);
            }
            catch (Exception e)
            {
                Blockbuster.LOGGER.warn("Failed to map changed file to a texture identifier: {}", path, e);
            }

            if (id != null)
            {
                reload(id);
            }
        }
    }

    /**
     * Whole-pack reload used by the dashboard "reload models/skins" buttons.
     */
    public static void reloadAll()
    {
        try
        {
            reloadAllHandler.run();
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to reload all textures/models", e);
        }
    }

    private static void run(Runnable action, ResourceLocation id)
    {
        try
        {
            action.run();
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to reload texture {}", id, e);
        }
    }
}
