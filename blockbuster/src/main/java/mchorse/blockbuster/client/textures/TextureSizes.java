package mchorse.blockbuster.client.textures;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.blockbuster_pack.morphs.ImageMorph;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import org.lwjgl.opengl.GL11;

public final class TextureSizes implements ImageMorph.ITextureSizeProvider
{
    private static final int WIDTH = GL11.GL_TEXTURE_WIDTH;
    private static final int HEIGHT = GL11.GL_TEXTURE_HEIGHT;

    public static void install()
    {
        ImageMorph.textureSizeProvider = new TextureSizes();
    }

    @Override
    public int getWidth(ResourceLocation texture)
    {
        return texture == null ? 0 : width(texture.toIdentifier());
    }

    @Override
    public int getHeight(ResourceLocation texture)
    {
        return texture == null ? 0 : height(texture.toIdentifier());
    }

    public static int width(net.minecraft.resources.ResourceLocation texture)
    {
        return size(texture, WIDTH);
    }

    public static int height(net.minecraft.resources.ResourceLocation texture)
    {
        return size(texture, HEIGHT);
    }

    private static int size(net.minecraft.resources.ResourceLocation texture, int parameter)
    {
        if (texture == null || !RenderSystem.isOnRenderThread())
        {
            return 0;
        }

        Minecraft mc = Minecraft.getInstance();
        TextureManager textures = mc == null ? null : mc.getTextureManager();

        if (textures == null)
        {
            return 0;
        }

        AbstractTexture object = textures.getTexture(texture, null);

        if (object instanceof DynamicTexture)
        {
            DynamicTexture backed = (DynamicTexture) object;

            if (backed.getPixels() != null)
            {
                return parameter == WIDTH ? backed.getPixels().getWidth() : backed.getPixels().getHeight();
            }
        }

        if (object == null)
        {
            object = textures.getTexture(texture);
        }

        int id = object == null ? 0 : object.getId();

        if (id <= 0)
        {
            return 0;
        }

        GlStateManager._bindTexture(id);

        return GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, parameter);
    }
}
