package mchorse.blockbuster.client.textures;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import at.dhyan.open_imaging.GifDecoder.GifImage;
import mchorse.blockbuster.client.compat.iris.IrisPbrGifBridge;
import mchorse.blockbuster.utils.mclib.GifFolder;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;

public class GifProcessThread implements Runnable
{
    public static final Map<net.minecraft.resources.ResourceLocation, GifProcessThread> THREADS = new HashMap<net.minecraft.resources.ResourceLocation, GifProcessThread>();

    public static Supplier<TextureRegistry> registry = TextureRegistry::get;

    public static FrameTextureFactory frameFactory = GifFrameTexture::new;

    public net.minecraft.resources.ResourceLocation texture;
    public GifFolder gifFile;

    @FunctionalInterface
    public interface FrameTextureFactory
    {
        AbstractTexture create(GifFolder gif, int index);
    }

    public GifProcessThread(net.minecraft.resources.ResourceLocation texture, GifFolder gif)
    {
        this.texture = texture;
        this.gifFile = gif;
    }

    @Override
    public void run()
    {
        try
        {
            TextureRegistry textures = registry.get();

            GifImage image = this.gifFile.gif;
            int[] delays = new int[image.getFrameCount()];
            net.minecraft.resources.ResourceLocation[] frames = new net.minecraft.resources.ResourceLocation[delays.length];

            for (int i = 0; i < delays.length; i++)
            {
                delays[i] = image.getDelay(i);
                frames[i] = frameLocation(this.texture, i);

                AbstractTexture frame = frameFactory.create(this.gifFile, i);

                /* register replaces and closes any stale frame texture. */
                textures.register(frames[i], frame);

                if (frame instanceof GifFrameTexture)
                {
                    IrisPbrGifBridge.trackFrame((GifFrameTexture) frame);
                }
            }

            GifTexture texture = new GifTexture(this.texture, delays, frames);

            textures.register(this.texture, texture);

            texture.calculateDuration();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public static net.minecraft.resources.ResourceLocation frameLocation(net.minecraft.resources.ResourceLocation texture, int i)
    {
        return new ResourceLocation(texture.getNamespace(), texture.getPath() + ">/frame" + i + ".png").toIdentifier();
    }

    public static void create(net.minecraft.resources.ResourceLocation location, GifFolder gif)
    {
        GifProcessThread thread = new GifProcessThread(location, gif);

        THREADS.put(location, thread);
        thread.run();
        THREADS.remove(location);
    }
}
