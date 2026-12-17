package mchorse.blockbuster.client.compat.iris;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import mchorse.blockbuster.client.textures.GifFrameTexture;
import mchorse.blockbuster.client.textures.GifTexture;
import mchorse.blockbuster.client.textures.VoxPaletteTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;

public final class IrisPbrGifBridge
{
    public static final String REGISTRY_CLASS = "net.irisshaders.iris.texture.pbr.loader.PBRTextureLoaderRegistry";
    public static final String LOADER_CLASS = "net.irisshaders.iris.texture.pbr.loader.PBRTextureLoader";
    public static final String CONSUMER_CLASS = LOADER_CLASS + "$PBRTextureConsumer";
    public static final String TRACKER_CLASS = "net.irisshaders.iris.texture.TextureTracker";

    public interface Sink
    {
        boolean registerLoader(Class<? extends AbstractTexture> type);

        /** Iris' {@code TextureTracker.INSTANCE.trackTexture(glId, texture)}. */
        void trackTexture(int glId, AbstractTexture texture);
    }

    public static Sink sink;

    private static boolean setupDone;
    private static boolean installed;

    private static Method registerMethod;
    private static Object registryInstance;
    private static Object trackerInstance;
    private static Method trackMethod;
    private static Method acceptNormal;
    private static Method acceptSpecular;

    private IrisPbrGifBridge()
    {}

    public static boolean setup()
    {
        if (setupDone)
        {
            return installed;
        }

        setupDone = true;

        if (sink != null)
        {
            /* Non-short-circuit on purpose: every class is offered exactly once
             * per JVM, whatever the registry answers to the one before it. */
            installed = sink.registerLoader(GifFrameTexture.class)
                & sink.registerLoader(GifTexture.class)
                & sink.registerLoader(VoxPaletteTexture.class);

            return installed;
        }

        if (!IrisCompat.isLoaded())
        {
            return false;
        }

        try
        {
            Class<?> registry = Class.forName(REGISTRY_CLASS);
            Class<?> loader = Class.forName(LOADER_CLASS);
            Class<?> consumer = Class.forName(CONSUMER_CLASS);

            acceptNormal = consumer.getMethod("acceptNormalTexture", AbstractTexture.class);
            acceptSpecular = consumer.getMethod("acceptSpecularTexture", AbstractTexture.class);

            registryInstance = registry.getField("INSTANCE").get(null);
            registerMethod = registry.getMethod("register", Class.class, loader);

            Object proxy = Proxy.newProxyInstance(loader.getClassLoader(), new Class<?>[] {loader}, handler());

            registerMethod.invoke(registryInstance, GifFrameTexture.class, proxy);
            registerMethod.invoke(registryInstance, GifTexture.class, proxy);
            registerMethod.invoke(registryInstance, VoxPaletteTexture.class, proxy);

            installed = true;
        }
        catch (Throwable t)
        {
            installed = false;
        }

        return installed;
    }

    /** Whether the PBR loader was successfully registered with Iris. */
    public static boolean isInstalled()
    {
        return installed;
    }

    public static void trackFrame(GifFrameTexture frame)
    {
        if (frame == null || !installed)
        {
            return;
        }

        /* getGlId() allocates the GL object on first call - which is exactly why
         * the `installed` guard comes first and is never reordered. */
        track(frame.getId(), frame);
    }

    public static void trackPalette(VoxPaletteTexture palette)
    {
        if (palette == null || !installed)
        {
            return;
        }

        track(palette.getId(), palette);
    }

    public static void track(int glId, AbstractTexture texture)
    {
        if (!installed)
        {
            return;
        }

        try
        {
            if (sink != null)
            {
                sink.trackTexture(glId, texture);

                return;
            }

            if (trackMethod == null)
            {
                Class<?> tracker = Class.forName(TRACKER_CLASS);

                trackerInstance = tracker.getField("INSTANCE").get(null);
                trackMethod = tracker.getMethod("trackTexture", int.class, AbstractTexture.class);
            }

            trackMethod.invoke(trackerInstance, glId, texture);
        }
        catch (Throwable t)
        {}
    }

    private static InvocationHandler handler()
    {
        return (proxy, method, args) ->
        {
            if (!"load".equals(method.getName()) || args == null || args.length != 3)
            {
                return objectMethod(proxy, method, args);
            }

            try
            {
                AbstractTexture normal = pbrTextureFor(args[0], PbrFramePacker.NORMAL);
                AbstractTexture specular = pbrTextureFor(args[0], PbrFramePacker.SPECULAR);

                if (normal != null)
                {
                    acceptNormal.invoke(args[2], normal);
                }

                if (specular != null)
                {
                    acceptSpecular.invoke(args[2], specular);
                }
            }
            catch (Throwable t)
            {}

            return null;
        };
    }

    public static AbstractTexture pbrTextureFor(Object texture, int type)
    {
        if (texture instanceof GifTexture)
        {
            return new GifPbrTexture((GifTexture) texture, type);
        }

        if (texture instanceof GifFrameTexture)
        {
            return new GifPbrTexture((GifFrameTexture) texture, type);
        }

        if (texture instanceof VoxPaletteTexture)
        {
            return ((VoxPaletteTexture) texture).getPbrTexture(type);
        }

        return null;
    }

    /** {@link Object}'s three methods reach the handler too; answer them sanely. */
    private static Object objectMethod(Object proxy, Method method, Object[] args)
    {
        String name = method.getName();

        if ("toString".equals(name))
        {
            return "IrisPbrGifBridge$PBRTextureLoader";
        }

        if ("hashCode".equals(name))
        {
            return System.identityHashCode(proxy);
        }

        if ("equals".equals(name))
        {
            return args != null && args.length == 1 && args[0] == proxy;
        }

        return null;
    }

    public static void reset()
    {
        sink = null;
        setupDone = false;
        installed = false;
        registerMethod = null;
        registryInstance = null;
        trackerInstance = null;
        trackMethod = null;
        acceptNormal = null;
        acceptSpecular = null;
    }
}
