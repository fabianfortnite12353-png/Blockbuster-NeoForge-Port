package mchorse.blockbuster.client.textures;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;

import javax.imageio.ImageIO;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.ActorsPack;
import mchorse.blockbuster.utils.mclib.GifFolder;
import mchorse.blockbuster.utils.mclib.GifFrameFile;
import mchorse.mclib.utils.NextTickQueue;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.blockbuster.fabric.EnvType;
import mchorse.blockbuster.fabric.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class SkinPipelineWiring
{
    private static final Set<net.minecraft.resources.ResourceLocation> PENDING = Collections.synchronizedSet(new HashSet<net.minecraft.resources.ResourceLocation>());

    public static Executor renderExecutor;

    private SkinPipelineWiring()
    {}

    public static void install()
    {
        ActorsPack.gifFileFactory = (folder, child) -> new GifFrameFile(folder, child);

        ActorsPack.gifHandler = SkinPipelineWiring::handleGif;

        ActorsPack.urlSkinResolver = (domain, path) ->
            URLDownloadThread.handleURLSkins(new ResourceLocation(domain, path));
    }

    public static void tick()
    {
        if (ClientProxy.clientPlayerPresent.getAsBoolean())
        {
            GifTexture.updateTick();
        }
    }

    public static InputStream handleGif(String domain, String gifPath, File file)
    {
        GifFolder folder;
        int index = 0;

        if (file instanceof GifFrameFile)
        {
            GifFrameFile frame = (GifFrameFile) file;

            folder = frame.parent;
            index = Math.max(frame.index, 0);
        }
        else
        {
            /* GifFolder decodes (or hits its own static cache) in its ctor. */
            folder = new GifFolder(file.getPath());
        }

        if (folder == null || !folder.exists())
        {
            return null;
        }

        schedule(new ResourceLocation(domain, gifPath).toIdentifier(), folder);

        return placeholder(folder, index);
    }

    private static void schedule(net.minecraft.resources.ResourceLocation location, GifFolder gif)
    {
        if (GifProcessThread.THREADS.containsKey(location) || !PENDING.add(location))
        {
            return;
        }

        Runnable task = () ->
        {
            PENDING.remove(location);
            GifProcessThread.create(location, gif);
        };

        Executor executor = renderExecutor;

        if (executor != null)
        {
            executor.execute(task);

            return;
        }

        Minecraft client = Minecraft.getInstance();

        if (client == null)
        {
            /* No client to hop onto: drop the schedule rather than run GL work
             * on whatever thread we are on. */
            PENDING.remove(location);

            return;
        }

        /* Never client.execute: that runs inline on the render thread and loses
         * the race against TextureManager.registerTexture's post-load put. */
        NextTickQueue.CLIENT.post(task);
    }

    private static InputStream placeholder(GifFolder folder, int index)
    {
        try
        {
            BufferedImage frame = folder.gif.getFrame(index);

            if (frame == null)
            {
                return null;
            }

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();

            if (!ImageIO.write(frame, "png", bytes))
            {
                return null;
            }

            return new ByteArrayInputStream(bytes.toByteArray());
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to build a PNG placeholder for a GIF skin frame {}", index, e);

            return null;
        }
    }

    /** Test/teardown helper. */
    public static void resetPending()
    {
        PENDING.clear();
    }
}
