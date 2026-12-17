package mchorse.blockbuster.client.textures;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.Executor;

import mchorse.blockbuster.Blockbuster;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.blockbuster.fabric.EnvType;
import mchorse.blockbuster.fabric.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

@Environment(EnvType.CLIENT)
public class URLDownloadThread implements Runnable
{
    /**
     * Look, MA! I'm Google Chrome on OS X!!! xD
     */
    public static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_11_6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/70.0.3538.110 Safari/537.36";

    public static final String FALLBACK = "/assets/blockbuster/textures/blocks/black.png";

    public static Executor renderExecutor;

    private final ResourceLocation url;

    public URLDownloadThread(ResourceLocation url)
    {
        this.url = url;
    }

    public ResourceLocation getUrl()
    {
        return this.url;
    }

    public static boolean isURL(ResourceLocation location)
    {
        String domain = location.getResourceDomain();
        String path = location.getResourcePath();

        return (domain.equals("http") || domain.equals("https")) && path.startsWith("//") && !path.endsWith(".mcmeta");
    }

    public static InputStream downloadImage(final ResourceLocation url) throws IOException
    {
        URLConnection con = new URL(url.toString()).openConnection();
        con.setRequestProperty("User-Agent", USER_AGENT);

        InputStream stream = con.getInputStream();
        String type = con.getHeaderField("Content-Type");

        if (type != null && !type.startsWith("image/"))
        {
            return null;
        }

        return stream;
    }

    public static InputStream handleURLSkins(ResourceLocation location)
    {
        try
        {
            if (Blockbuster.syncedURLTextureDownload.get())
            {
                InputStream stream = downloadImage(location);

                if (stream == null)
                {
                    throw new IOException("Couldn't download image...");
                }

                return stream;
            }
            else
            {
                schedule(new URLDownloadThread(location));
            }
        }
        catch (IOException e)
        {}

        /* Make it a black pixel in case it fails */
        return fallbackStream();
    }

    public static InputStream fallbackStream()
    {
        return URLDownloadThread.class.getResourceAsStream(FALLBACK);
    }

    public static void addToManager(ResourceLocation url, InputStream is) throws IOException
    {
        NativeImage image = NativeImage.read(is);
        DynamicTexture texture = new DynamicTexture(image);

        Minecraft.getInstance().getTextureManager().register(url.toIdentifier(), texture);
    }

    @Override
    public void run()
    {
        try
        {
            InputStream stream = downloadImage(this.url);

            if (stream != null)
            {
                addToManager(this.url, stream);
            }
        }
        catch (IOException e)
        {}
    }

    private static void schedule(Runnable task)
    {
        if (renderExecutor != null)
        {
            renderExecutor.execute(task);

            return;
        }

        Minecraft client = Minecraft.getInstance();

        if (client != null)
        {
            client.execute(task);
        }
    }
}
