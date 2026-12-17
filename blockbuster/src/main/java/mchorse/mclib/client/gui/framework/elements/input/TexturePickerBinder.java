package mchorse.mclib.client.gui.framework.elements.input;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.blockbuster.client.textures.GifTexture;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import org.lwjgl.opengl.GL11;

public class TexturePickerBinder implements GuiTexturePicker.TextureBinder
{
    private int width;
    private int height;

    public static void install()
    {
        GuiTexturePicker.textureBinder = new TexturePickerBinder();
    }

    @Override
    public void bind(ResourceLocation location) throws Exception
    {
        net.minecraft.resources.ResourceLocation id = location == null ? null : location.toIdentifier();

        if (id == null)
        {
            throw new IllegalArgumentException("No texture location to bind");
        }

        Minecraft mc = Minecraft.getInstance();
        TextureManager manager = mc == null ? null : mc.getTextureManager();

        if (manager == null)
        {
            throw new IllegalStateException("No texture manager (headless)");
        }

        manager.getTexture(id);

        int ticks = mc.player == null ? GifTexture.globalTick : mc.player.tickCount;
        net.minecraft.resources.ResourceLocation bound = GifTexture.resolveFrame(id, ticks, mc.getTimer().getGameTimeDeltaPartialTick(false));
        AbstractTexture texture = manager.getTexture(bound);
        int glId = texture == null ? 0 : texture.getId();

        if (glId <= 0)
        {
            throw new IllegalStateException("Texture " + id + " has no GL object");
        }

        RenderSystem.setShaderTexture(0, bound);
        GlStateManager._bindTexture(glId);

        if (texture instanceof DynamicTexture && ((DynamicTexture) texture).getPixels() != null)
        {
            this.width = ((DynamicTexture) texture).getPixels().getWidth();
            this.height = ((DynamicTexture) texture).getPixels().getHeight();
        }
        else
        {
            this.width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
            this.height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        }
    }

    @Override
    public int getWidth()
    {
        return this.width;
    }

    @Override
    public int getHeight()
    {
        return this.height;
    }
}
