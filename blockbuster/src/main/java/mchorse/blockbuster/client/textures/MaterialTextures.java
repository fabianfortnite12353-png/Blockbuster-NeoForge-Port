package mchorse.blockbuster.client.textures;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.api.formats.obj.OBJMaterial;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.mclib.client.render.McLibRenderLayers;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.function.Function;

public final class MaterialTextures
{
    private MaterialTextures()
    {}

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static boolean setup(Map<ResourceLocation, AbstractTexture> map, Function<ResourceLocation, AbstractTexture> factory, ResourceLocation id)
    {
        if (map == null || id == null)
        {
            return false;
        }

        AbstractTexture texture = map.get(id);

        if (texture != null && !(texture instanceof MipmapTexture))
        {
            /* remove-then-close: the entry is gone before the close, so a
             * second setup() on the same material cannot close it twice. */
            AbstractTexture removed = map.remove(id);

            texture = null;

            if (removed != null)
            {
                try
                {
                    removed.close();
                }
                catch (Exception e)
                {
                    Blockbuster.LOGGER.warn("Failed to release the texture replaced by a mipmapped material texture '" + id + "'", e);
                }
            }
        }

        if (texture == null && factory != null)
        {
            try
            {
                texture = factory.apply(id);

                if (texture != null)
                {
                    map.put(id, texture);
                }
            }
            catch (Exception e)
            {
                Blockbuster.LOGGER.warn("An error occurred during loading manually a mipmap'd texture '" + id + "'", e);

                texture = null;
            }
        }

        return texture instanceof MipmapTexture;
    }

    public static int[] filterEnums(OBJMaterial material, boolean loaded)
    {
        return TextureRegistry.filterEnums(material != null && material.linear, loaded);
    }

    public static boolean setup(OBJMaterial material)
    {
        if (material == null || !material.useTexture || material.texture == null)
        {
            return false;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc == null)
        {
            return false;
        }

        try
        {
            ResourceLocation id = material.texture.toIdentifier();
            TextureRegistry registry = TextureRegistry.get();

            boolean loaded = setup(registry.map(), (location) ->
            {
                MipmapTexture texture = new MipmapTexture(location);

                try
                {
                    texture.load(mc.getResourceManager());
                }
                catch (Exception e)
                {
                    throw new RuntimeException(e);
                }

                return texture;
            }, id);

            registry.setFilter(id, material.linear, loaded);

            return loaded;
        }
        catch (Throwable t)
        {
            /* Total: a material whose texture cannot be set up renders with
             * whatever the texture manager resolves, never crashes the model. */
            Blockbuster.LOGGER.warn("Failed to set up the material texture for '" + material.name + "'", t);

            return false;
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public interface Consumers
    {
        VertexConsumer get(ResourceLocation texture);
    }

    public static Consumers ambient()
    {
        MorphRenderContext context = MorphRenderContext.current();
        MultiBufferSource consumers = context == null ? null : context.consumers;

        if (consumers == null)
        {
            return null;
        }

        return (texture) -> consumers.getBuffer(McLibRenderLayers.model(texture, ModelCustom.isKeyingFrame()));
    }

    public static VertexConsumer pick(Consumers consumers, ResourceLocation texture, VertexConsumer fallback)
    {
        if (consumers == null || texture == null)
        {
            return fallback;
        }

        VertexConsumer consumer = consumers.get(texture);

        return consumer == null ? fallback : consumer;
    }
}
