package mchorse.blockbuster.client.textures;

import java.io.IOException;
import java.util.Arrays;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.legacy.LegacyTexturePath;
import mchorse.mclib.utils.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

public class GifTexture extends AbstractTexture
{
    public static int globalTick = 0;
    public static int entityTick = -1;

    /** One-time warning latch for zero-duration GIFs (see {@link #frameIndex}). */
    private static boolean warnedZeroDuration = false;

    public ResourceLocation base;
    public ResourceLocation[] frames;
    public int[] delays;

    public int duration;

    public static ResourceLocation resolveFrame(ResourceLocation location, int ticks, float partialTicks)
    {
        TextureManager textures = Minecraft.getInstance().getTextureManager();

        location = LegacyTexturePath.translate(location);

        if (location.getPath().endsWith("gif"))
        {
            AbstractTexture object = textures.getTexture(location, null);

            if (object instanceof GifTexture)
            {
                location = ((GifTexture) object).getFrame(ticks, partialTicks);
            }
        }

        return location;
    }

    public static void updateTick()
    {
        globalTick += 1;
    }

    public static void bindTexture(ResourceLocation texture, int ticks, float partialTicks)
    {
        RenderSystem.setShaderTexture(0, resolveFrame(texture, ticks, partialTicks));
    }

    public GifTexture(ResourceLocation texture, int[] delays, ResourceLocation[] frames)
    {
        this.base = texture;
        this.delays = Arrays.copyOf(delays, delays.length);
        this.frames = frames;
    }

    public void calculateDuration()
    {
        this.duration = 0;

        for (int delay : this.delays)
        {
            this.duration += delay;
        }
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException
    {}

    @Override
    public int getId()
    {
        Minecraft mc = Minecraft.getInstance();
        TextureManager textures = mc.getTextureManager();
        ResourceLocation rl = this.getFrame(entityTick > -1 ? entityTick : globalTick, mc.getTimer().getGameTimeDeltaPartialTick(false));

        AbstractTexture texture = textures.getTexture(rl);

        return texture.getId();
    }

    public GifFrameTexture currentFrameTexture()
    {
        try
        {
            Minecraft mc = Minecraft.getInstance();
            ResourceLocation rl = this.getFrame(entityTick > -1 ? entityTick : globalTick, mc.getTimer().getGameTimeDeltaPartialTick(false));
            AbstractTexture texture = mc.getTextureManager().getTexture(rl);

            return texture instanceof GifFrameTexture ? (GifFrameTexture) texture : null;
        }
        catch (Throwable t)
        {
            return null;
        }
    }

    @Override
    public void close()
    {}

    public ResourceLocation getFrame(int ticks, float partialTicks)
    {
        return this.frames[frameIndex(this.delays, this.duration, ticks, partialTicks)];
    }

    public static int frameIndex(int[] delays, int duration, int ticks, float partialTicks)
    {
        if (duration <= 0)
        {
            if (!warnedZeroDuration)
            {
                Blockbuster.LOGGER.warn("Encountered a GIF with zero total frame duration; pinning to frame 0 (static image).");
                warnedZeroDuration = true;
            }

            return 0;
        }

        int tick = (int) ((ticks + partialTicks) * 5 % duration);

        int accumulated = 0;
        int index = 0;

        for (int delay : delays)
        {
            accumulated += delay;

            if (tick < accumulated)
            {
                break;
            }

            index++;
        }

        return MathUtils.clamp(index, 0, delays.length - 1);
    }
}
