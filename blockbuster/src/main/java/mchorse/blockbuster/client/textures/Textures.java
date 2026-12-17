package mchorse.blockbuster.client.textures;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.utils.keys.LangKey;
import mchorse.mclib.utils.ReflectionUtils;
import mchorse.mclib.utils.resources.MultiResourceLocation;
import mchorse.mclib.utils.resources.MultiskinThread;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.mclib.utils.resources.TextureProcessor;
import mchorse.blockbuster.fabric.ResourceManagerHelper;
import mchorse.blockbuster.fabric.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class Textures
{
    public static final Set<net.minecraft.resources.ResourceLocation> MULTISKIN_KEYS = Collections.synchronizedSet(new HashSet<net.minecraft.resources.ResourceLocation>());

    public static void init()
    {
        installSeams();

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener()
        {
            @Override
            public net.minecraft.resources.ResourceLocation getFabricId()
            {
                return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("mclib", "multiskin_reload");
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager)
            {
                LangKey.lastTime = System.currentTimeMillis();

                Minecraft mc = Minecraft.getInstance();

                if (mc != null && McLib.multiskinClear.get())
                {
                    clearMultiTextures(ReflectionUtils.getTextures(mc.getTextureManager()));
                }
            }
        });
    }

    public static void installSeams()
    {
        MultiskinThread.uploader = Textures::uploadMultiskin;

        MultiskinThread.ready = Textures::isMultiskinReady;

        TextureProcessor.renderThreadExecutor = (runnable) -> Minecraft.getInstance().execute(runnable);

        TextureProcessor.streamProvider = Textures::multiskinStream;
    }

    public static InputStream multiskinStream(ResourceLocation location) throws IOException
    {
        Minecraft mc = Minecraft.getInstance();
        ResourceManager manager = mc == null ? null : mc.getResourceManager();

        if (manager == null)
        {
            return TextureProcessor.defaultStream(location);
        }

        return multiskinStream(manager, location);
    }

    public static InputStream multiskinStream(ResourceManager manager, ResourceLocation location) throws IOException
    {
        if (manager == null || location == null)
        {
            throw new FileNotFoundException(String.valueOf(location));
        }

        net.minecraft.resources.ResourceLocation id = location.toIdentifier();
        Optional<Resource> resource = manager.getResource(id);

        if (resource.isPresent())
        {
            return resource.get().open();
        }

        throw new FileNotFoundException(id.toString());
    }

    public static boolean isMultiskinReady(MultiResourceLocation location)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getTextureManager() == null)
        {
            return false;
        }

        return isMultiskinReady(ReflectionUtils.getTextures(mc.getTextureManager()), location);
    }

    public static boolean isMultiskinReady(Map<net.minecraft.resources.ResourceLocation, AbstractTexture> textures, MultiResourceLocation location)
    {
        return textures != null && location != null && textures.get(location.toIdentifier()) != null;
    }

    public static void clearMultiTextures(Map<net.minecraft.resources.ResourceLocation, AbstractTexture> textures)
    {
        synchronized (MULTISKIN_KEYS)
        {
            for (net.minecraft.resources.ResourceLocation id : MULTISKIN_KEYS)
            {
                AbstractTexture texture = textures.remove(id);

                if (texture != null)
                {
                    texture.close();
                }
            }

            MULTISKIN_KEYS.clear();
        }
    }

    private static void uploadMultiskin(MultiResourceLocation location, BufferedImage image)
    {
        NativeImage nativeImage;

        try
        {
            nativeImage = NativeImages.fromBufferedImage(image);
        }
        catch (Exception e)
        {
            return;
        }

        net.minecraft.resources.ResourceLocation id = location.toIdentifier();
        int w = nativeImage.getWidth();
        int h = nativeImage.getHeight();

        Minecraft.getInstance().execute(() ->
        {
            try
            {
                TextureRegistry registry = TextureRegistry.get();
                AbstractTexture texture = registry.get(id);

                if (texture == null)
                {
                    return;
                }

                int glId = texture.getId();

                /* Grow (or shrink) the GL texture to the composite size, then
                 * upload pixels. prepareImage binds the id. */
                TextureUtil.prepareImage(glId, w, h);

                /* Defensive: clear any leftover unpack state before upload so
                 * a future raw-GL path cannot inherit a bad ROW_LENGTH. */
                GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
                GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
                GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
                GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);

                RenderSystem.bindTexture(glId);
                nativeImage.upload(0, 0, 0, false);

                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            }
            finally
            {
                nativeImage.close();
            }
        });
    }
}
