package mchorse.blockbuster.client.commands;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.model.parsing.ModelExtrudedLayer;
import mchorse.blockbuster.client.textures.TextureRegistry;
import mchorse.blockbuster.commands.model.ITextureRegistryOps;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.AbstractTexture;
import java.util.List;

public class ClientTextureRegistryOps implements ITextureRegistryOps
{
    public static final ClientTextureRegistryOps INSTANCE = new ClientTextureRegistryOps();

    @Override
    public Status reportStatus(ResourceLocation location)
    {
        if (location == null)
        {
            return Status.ABSENT;
        }

        try
        {
            return TextureRegistry.get().status(location.toIdentifier(), TextureRegistry.missingTexture());
        }
        catch (Exception e)
        {
            /* Total: a report must never take down the command. */
            Blockbuster.LOGGER.warn("Failed to query the texture status of " + location, e);

            return Status.ABSENT;
        }
    }

    @Override
    public void clearTextures(String prefix)
    {
        String path = prefix == null ? "" : prefix;

        try
        {
            AbstractTexture missing = TextureRegistry.missingTexture();
            List<net.minecraft.resources.ResourceLocation> removed = TextureRegistry.get().clearDynamic(path, missing);

            if (!path.isEmpty())
            {
                for (net.minecraft.resources.ResourceLocation id : removed)
                {
                    ModelExtrudedLayer.clearByIdentifier(id);
                }
            }
        }
        catch (Exception e)
        {
            /* Total: keep going to the wholesale extruded-layer clear below,
             * which is what the user asked for either way. */
            Blockbuster.LOGGER.warn("Failed to clear Blockbuster's dynamic textures", e);
        }

        if (path.isEmpty())
        {
            ModelExtrudedLayer.clear();
        }
    }
}
