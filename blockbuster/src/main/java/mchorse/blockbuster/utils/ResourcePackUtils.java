package mchorse.blockbuster.utils;

import mchorse.blockbuster.Blockbuster;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ResourcePackUtils
{
    public static final String PICTURES_PREFIX = "textures";

    public static List<ResourceLocation> getAllPictures(ResourceManager manager)
    {
        List<ResourceLocation> locations = new ArrayList<ResourceLocation>();

        if (manager == null)
        {
            return locations;
        }

        try
        {
            for (net.minecraft.resources.ResourceLocation id : manager.listResources(PICTURES_PREFIX, ResourcePackUtils::isPicture).keySet())
            {
                locations.add(RLUtils.create(id.getNamespace(), id.getPath()));
            }
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to enumerate the mod's own pictures", e);
        }

        locations.sort(Comparator.comparing(ResourceLocation::getResourcePath));

        return locations;
    }

    private static boolean isPicture(net.minecraft.resources.ResourceLocation id)
    {
        return id.getNamespace().equals(Blockbuster.MOD_ID) && id.getPath().endsWith(".png");
    }
}
