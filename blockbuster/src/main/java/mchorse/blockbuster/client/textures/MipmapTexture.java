package mchorse.blockbuster.client.textures;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.blockbuster.utils.TextureUtils;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public class MipmapTexture extends SimpleTexture
{
    public static ByteBuffer bytesFromBuffer(BufferedImage image)
    {
        byte[] bytes = TextureUtils.bytesFromBuffer(image);
        ByteBuffer buffer = ByteBuffer.allocateDirect(bytes.length);

        buffer.put(bytes);
        buffer.flip();

        return buffer;
    }

    public MipmapTexture(ResourceLocation location)
    {
        super(location);
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException
    {
        super.load(resourceManager);

        InputStream stream = null;

        try
        {
            stream = resourceManager.open(this.location);

            BufferedImage image = ImageIO.read(stream);

            int w = image.getWidth();
            int h = image.getHeight();

            RenderSystem.bindTexture(this.getId());

            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MIN_LOD, 0);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, 3);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 3);
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_LOD_BIAS, 0.0F);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST_MIPMAP_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, bytesFromBuffer(image));

            /* Core-profile replacement for GL_GENERATE_MIPMAP */
            GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
        }
        finally
        {
            if (stream != null)
            {
                try
                {
                    stream.close();
                }
                catch (IOException e)
                {}
            }
        }
    }
}
