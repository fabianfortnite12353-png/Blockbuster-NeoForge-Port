package mchorse.blockbuster.client.textures;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.commands.model.ITextureRegistryOps;
import mchorse.blockbuster.utils.TextureUtils;
import mchorse.mclib.utils.ReflectionUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

public class TextureRegistry
{
    public static final List<String> DYNAMIC_DOMAINS = Collections.unmodifiableList(
        Arrays.asList("c.s", "s&b", "b.a", "http", "https"));

    public static final Set<String> DYNAMIC_NAMESPACES;

    static
    {
        Set<String> namespaces = new LinkedHashSet<String>();

        for (String domain : DYNAMIC_DOMAINS)
        {
            namespaces.add(ResourceLocation.sanitizeDomain(domain));
        }

        DYNAMIC_NAMESPACES = Collections.unmodifiableSet(namespaces);
    }

    private final Map<net.minecraft.resources.ResourceLocation, AbstractTexture> textures;

    public TextureRegistry(Map<net.minecraft.resources.ResourceLocation, AbstractTexture> textures)
    {
        this.textures = textures;
    }

    public static TextureRegistry get()
    {
        return new TextureRegistry(ReflectionUtils.getTextures(Minecraft.getInstance().getTextureManager()));
    }

    public Map<net.minecraft.resources.ResourceLocation, AbstractTexture> map()
    {
        return this.textures;
    }

    public List<net.minecraft.resources.ResourceLocation> snapshot()
    {
        List<net.minecraft.resources.ResourceLocation> list = new ArrayList<net.minecraft.resources.ResourceLocation>(this.textures.keySet());

        Collections.sort(list, (a, b) -> a.toString().compareTo(b.toString()));

        return list;
    }

    public AbstractTexture get(net.minecraft.resources.ResourceLocation id)
    {
        return this.textures.get(id);
    }

    public static AbstractTexture missingTexture()
    {
        if (missingUnavailable)
        {
            return null;
        }

        try
        {
            return MissingTextureAtlasSprite.getTexture();
        }
        catch (Throwable t)
        {
            missingUnavailable = true;

            return null;
        }
    }

    private static boolean missingUnavailable;

    public static ITextureRegistryOps.Status classify(AbstractTexture texture, AbstractTexture missing)
    {
        if (texture == null)
        {
            return ITextureRegistryOps.Status.ABSENT;
        }

        return texture == missing ? ITextureRegistryOps.Status.MISSING : ITextureRegistryOps.Status.LOADED;
    }

    public ITextureRegistryOps.Status status(net.minecraft.resources.ResourceLocation id, AbstractTexture missing)
    {
        return classify(this.textures.get(id), missing);
    }

    public List<net.minecraft.resources.ResourceLocation> clearDynamic(String prefix, AbstractTexture missing)
    {
        String path = ResourceLocation.sanitizePath(prefix == null ? "" : prefix);
        List<net.minecraft.resources.ResourceLocation> removed = new ArrayList<net.minecraft.resources.ResourceLocation>();
        List<AbstractTexture> close = new ArrayList<AbstractTexture>();
        Iterator<Map.Entry<net.minecraft.resources.ResourceLocation, AbstractTexture>> it = this.textures.entrySet().iterator();

        while (it.hasNext())
        {
            Map.Entry<net.minecraft.resources.ResourceLocation, AbstractTexture> entry = it.next();
            net.minecraft.resources.ResourceLocation key = entry.getKey();
            AbstractTexture texture = entry.getValue();

            if (texture == null || !DYNAMIC_NAMESPACES.contains(key.getNamespace()) || !key.getPath().startsWith(path))
            {
                continue;
            }

            removed.add(key);
            close.add(texture);
            it.remove();
        }

        for (AbstractTexture texture : close)
        {
            if (texture != missing)
            {
                try
                {
                    texture.close();
                }
                catch (Exception e)
                {
                    /* Total: a texture that refuses to release is logged-and-
                     * ignored, never a crash mid-command. */
                    Blockbuster.LOGGER.warn("Failed to release a cleared texture", e);
                }
            }
        }

        return removed;
    }

    public void register(net.minecraft.resources.ResourceLocation id, AbstractTexture texture)
    {
        AbstractTexture old = this.textures.get(id);

        if (old != null && old != texture && old != missingTexture())
        {
            old.close();
        }

        this.textures.put(id, texture);
    }

    public void delete(net.minecraft.resources.ResourceLocation id)
    {
        AbstractTexture old = this.textures.remove(id);

        if (old != null)
        {
            old.close();
        }
    }

    public void alias(net.minecraft.resources.ResourceLocation from, net.minecraft.resources.ResourceLocation to)
    {
        AbstractTexture texture = this.textures.get(to);

        if (texture != null)
        {
            this.textures.put(from, texture);
        }
    }

    public static int[] filterEnums(boolean linear, boolean mipmap)
    {
        int min = linear
            ? (mipmap ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_LINEAR)
            : (mipmap ? GL11.GL_NEAREST_MIPMAP_LINEAR : GL11.GL_NEAREST);
        int mag = linear ? GL11.GL_LINEAR : GL11.GL_NEAREST;

        return new int[] {min, mag};
    }

    public void setFilter(net.minecraft.resources.ResourceLocation id, boolean linear, boolean mipmap)
    {
        AbstractTexture texture = this.textures.get(id);

        if (texture == null)
        {
            return;
        }

        int[] filter = filterEnums(linear, mipmap);

        try
        {
            RenderSystem.bindTexture(texture.getId());
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter[0]);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter[1]);
        }
        catch (Exception e)
        {
        }
    }

    public File export(net.minecraft.resources.ResourceLocation id, File folder, String baseName)
    {
        AbstractTexture texture = this.textures.get(id);

        if (texture == null)
        {
            return null;
        }

        try
        {
            BufferedImage image;

            if (texture instanceof DynamicTexture)
            {
                image = toBufferedImage(((DynamicTexture) texture).getPixels());
            }
            else
            {
                image = readBackFromGl(texture);
            }

            return writeImage(image, folder, baseName);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static File writeImage(BufferedImage image, File folder, String baseName) throws Exception
    {
        folder.mkdirs();

        File file = TextureUtils.getFirstAvailableFile(folder, baseName);

        ImageIO.write(image, "png", file);

        return file;
    }

    private static BufferedImage toBufferedImage(NativeImage source)
    {
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < h; y++)
        {
            for (int x = 0; x < w; x++)
            {
                /* NativeImage.getColor packs ABGR little-endian; repack to ARGB */
                int abgr = source.getPixelRGBA(x, y);
                int a = (abgr >> 24) & 0xFF;
                int b = (abgr >> 16) & 0xFF;
                int g = (abgr >> 8) & 0xFF;
                int r = abgr & 0xFF;

                image.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        return image;
    }

    private static BufferedImage readBackFromGl(AbstractTexture texture)
    {
        RenderSystem.bindTexture(texture.getId());

        int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);

        ByteBuffer buffer = ByteBuffer.allocateDirect(w * h * 4);

        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);

        byte[] rgba = new byte[w * h * 4];
        buffer.get(rgba);

        int[] argb = TextureUtils.argbFromRgba(rgba, w, h);
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        image.setRGB(0, 0, w, h, argb, 0, w);

        return image;
    }
}
