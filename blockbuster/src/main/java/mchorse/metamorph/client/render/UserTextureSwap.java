package mchorse.metamorph.client.render;

import java.util.Map;
import java.util.function.Consumer;

import mchorse.mclib.utils.ReflectionUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;

public class UserTextureSwap
{
    private AbstractTexture lastTexture;

    /** The id whose entry was overwritten, so the restore targets the same key. */
    private net.minecraft.resources.ResourceLocation swappedId;

    public boolean replace(Map<net.minecraft.resources.ResourceLocation, AbstractTexture> map, Consumer<net.minecraft.resources.ResourceLocation> loader, net.minecraft.resources.ResourceLocation userTexture, net.minecraft.resources.ResourceLocation mobTexture)
    {
        if (map == null || userTexture == null || mobTexture == null || userTexture.equals(mobTexture))
        {
            return false;
        }

        AbstractTexture object = map.get(userTexture);

        if (object == null && loader != null)
        {
            loader.accept(userTexture);
            object = map.get(userTexture);
        }

        if (object == null)
        {
            return false;
        }

        AbstractTexture mob = map.get(mobTexture);

        if (mob == null && loader != null)
        {
            loader.accept(mobTexture);
            mob = map.get(mobTexture);
        }

        if (mob == null)
        {
            return false;
        }

        this.lastTexture = mob;
        this.swappedId = mobTexture;
        map.put(mobTexture, object);

        return true;
    }

    public void restore(Map<net.minecraft.resources.ResourceLocation, AbstractTexture> map)
    {
        if (this.lastTexture == null)
        {
            return;
        }

        if (map != null && this.swappedId != null)
        {
            map.put(this.swappedId, this.lastTexture);
        }

        this.lastTexture = null;
        this.swappedId = null;
    }

    public boolean isSwapped()
    {
        return this.lastTexture != null;
    }

    /* --------------------------------------------------------------------- */
    /* Live client bindings                                                  */
    /* --------------------------------------------------------------------- */

    public boolean replace(ResourceLocation userTexture, net.minecraft.resources.ResourceLocation mobTexture)
    {
        if (userTexture == null)
        {
            return false;
        }

        TextureManager manager = textureManager();

        if (manager == null)
        {
            return false;
        }

        return this.replace(ReflectionUtils.getTextures(manager), manager::bindForSetup, userTexture.toIdentifier(), mobTexture);
    }

    public void restore()
    {
        if (this.lastTexture == null)
        {
            return;
        }

        TextureManager manager = textureManager();

        this.restore(manager == null ? null : ReflectionUtils.getTextures(manager));
    }

    public static void flush(MultiBufferSource consumers)
    {
        if (consumers instanceof MultiBufferSource.BufferSource immediate)
        {
            immediate.endBatch();
        }
    }

    private static TextureManager textureManager()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null ? null : mc.getTextureManager();
    }
}
