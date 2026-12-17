package mchorse.blockbuster.client.particles;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.blockbuster.client.textures.GifTexture;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.renderer.GameRenderer;

public class SnowstormRenderSetup
{
    public enum Shader
    {
        PARTICLE, POSITION_TEX_COLOR
    }

    public interface Gl
    {
        void shader(Shader shader);

        void texture(net.minecraft.resources.ResourceLocation texture, int ticks, float partialTicks);
    }

    public static final Gl REAL = new Gl()
    {
        @Override
        public void shader(Shader shader)
        {
            if (shader == Shader.PARTICLE)
            {
                RenderSystem.setShader(GameRenderer::getParticleShader);
            }
            else
            {
                RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            }
        }

        @Override
        public void texture(net.minecraft.resources.ResourceLocation texture, int ticks, float partialTicks)
        {
            GifTexture.bindTexture(texture, ticks, partialTicks);
        }
    };

    private SnowstormRenderSetup()
    {}

    public static void beginQuadPass(ResourceLocation texture, int ticks, float partialTicks)
    {
        beginQuadPass(REAL, texture, ticks, partialTicks);
    }

    /** As {@link #beginQuadPass(ResourceLocation, int, float)}, against a given GL. */
    public static void beginQuadPass(Gl gl, ResourceLocation texture, int ticks, float partialTicks)
    {
        gl.shader(Shader.PARTICLE);

        bindTexture(gl, texture, ticks, partialTicks);
    }

    public static void bindTexture(ResourceLocation texture, int ticks, float partialTicks)
    {
        bindTexture(REAL, texture, ticks, partialTicks);
    }

    /** As {@link #bindTexture(ResourceLocation, int, float)}, against a given GL. */
    public static void bindTexture(Gl gl, ResourceLocation texture, int ticks, float partialTicks)
    {
        gl.texture(resolve(texture), ticks, partialTicks);
    }

    public static net.minecraft.resources.ResourceLocation resolve(ResourceLocation texture)
    {
        return (texture == null ? BedrockScheme.DEFAULT_TEXTURE : texture).toIdentifier();
    }
}
