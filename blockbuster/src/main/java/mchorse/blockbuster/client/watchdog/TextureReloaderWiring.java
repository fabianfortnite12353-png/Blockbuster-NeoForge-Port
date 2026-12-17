package mchorse.blockbuster.client.watchdog;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.client.ActorsPack;
import mchorse.blockbuster.client.model.parsing.ModelExtrudedLayer;
import mchorse.blockbuster.client.textures.TextureRegistry;
import mchorse.blockbuster.utils.mclib.GifFolder;
import mchorse.blockbuster.utils.watchdog.TextureReloader;
import mchorse.mclib.utils.resources.MultiResourceLocation;
import mchorse.mclib.utils.resources.MultiResourceLocationManager;
import mchorse.mclib.utils.resources.MultiskinThread;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import java.io.File;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Supplier;

public final class TextureReloaderWiring
{
    public static Supplier<TextureRegistry> registry = TextureReloaderWiring::liveRegistry;

    public static Runnable packReloader = () -> CommonProxy.loadModels(false);

    private TextureReloaderWiring()
    {}

    /**
     * Fill all four {@link TextureReloader} slots. Idempotent.
     */
    public static void install()
    {
        TextureReloader.setTextureHandler(TextureReloaderWiring::reloadTexture);
        TextureReloader.setGifHandler(TextureReloaderWiring::reloadGif);
        TextureReloader.setMultiskinHandler(TextureReloaderWiring::reloadMultiskin);
        TextureReloader.setReloadAllHandler(TextureReloaderWiring::reloadAll);
    }

    /** Restore the seams to their production defaults (test teardown). */
    public static void resetSeams()
    {
        registry = TextureReloaderWiring::liveRegistry;
        packReloader = () -> CommonProxy.loadModels(false);
    }

    /* Handlers */

    public static void reloadTexture(net.minecraft.resources.ResourceLocation id)
    {
        if (id == null)
        {
            return;
        }

        evict(id);

        ModelExtrudedLayer.clearByIdentifier(id);
    }

    public static void reloadGif(net.minecraft.resources.ResourceLocation id)
    {
        if (id == null)
        {
            return;
        }

        evictGifCache(id);
        evictPrefix(id);

        ModelExtrudedLayer.clearByIdentifier(id);
    }

    public static void reloadMultiskin(net.minecraft.resources.ResourceLocation id)
    {
        if (id == null)
        {
            return;
        }

        ResourceLocation child = new ResourceLocation(id.getNamespace(), id.getPath());

        for (MultiResourceLocation multi : MultiResourceLocationManager.byChild(child))
        {
            MultiskinThread.add(multi);
        }
    }

    public static void reloadAll()
    {
        packReloader.run();
    }

    /* Texture-map surgery */

    private static void evict(net.minecraft.resources.ResourceLocation id)
    {
        TextureRegistry textures = registry();

        if (textures == null)
        {
            return;
        }

        AbstractTexture missing = TextureRegistry.missingTexture();
        AbstractTexture texture = textures.map().remove(id);

        close(texture, missing, id);
    }

    private static void evictPrefix(net.minecraft.resources.ResourceLocation id)
    {
        TextureRegistry textures = registry();

        if (textures == null)
        {
            return;
        }

        AbstractTexture missing = TextureRegistry.missingTexture();
        Iterator<Map.Entry<net.minecraft.resources.ResourceLocation, AbstractTexture>> it = textures.map().entrySet().iterator();

        while (it.hasNext())
        {
            Map.Entry<net.minecraft.resources.ResourceLocation, AbstractTexture> entry = it.next();
            net.minecraft.resources.ResourceLocation key = entry.getKey();

            if (key == null || !key.getNamespace().equals(id.getNamespace()) || !key.getPath().startsWith(id.getPath()))
            {
                continue;
            }

            AbstractTexture texture = entry.getValue();

            it.remove();
            close(texture, missing, key);
        }
    }

    private static void close(AbstractTexture texture, AbstractTexture missing, net.minecraft.resources.ResourceLocation id)
    {
        if (texture == null || texture == missing)
        {
            return;
        }

        try
        {
            texture.close();
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to release the reloaded texture {}", id, e);
        }
    }

    /* GIF decode cache */

    private static void evictGifCache(net.minecraft.resources.ResourceLocation id)
    {
        File file = null;

        try
        {
            file = ActorsPack.INSTANCE.findFile(id.getPath());
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to resolve the GIF file behind {}", id, e);
        }

        if (file != null)
        {
            String key = file.getPath() + ">";

            GifFolder.cache.remove(key);
            GifFolder.lastModified.remove(key);

            return;
        }

        String suffix = id.getPath() + ">";

        evictBySuffix(GifFolder.cache, suffix);
        evictBySuffix(GifFolder.lastModified, suffix);
    }

    private static void evictBySuffix(Map<String, ?> cache, String suffix)
    {
        Iterator<String> it = cache.keySet().iterator();

        while (it.hasNext())
        {
            String key = it.next();

            if (key != null && key.replace(File.separatorChar, '/').toLowerCase().endsWith(suffix))
            {
                it.remove();
            }
        }
    }

    private static TextureRegistry registry()
    {
        try
        {
            return registry.get();
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Texture registry is unavailable for a live reload", e);

            return null;
        }
    }

    private static TextureRegistry liveRegistry()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getTextureManager() == null)
        {
            return null;
        }

        return TextureRegistry.get();
    }
}
