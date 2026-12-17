package mchorse.blockbuster_pack.client;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.api.Model;
import mchorse.blockbuster_pack.BlockbusterSection;
import mchorse.mclib.utils.files.entries.AbstractEntry;
import mchorse.mclib.utils.files.entries.FileEntry;
import mchorse.mclib.utils.files.entries.FolderEntry;
import mchorse.mclib.utils.resources.ResourceLocation;

public class BlockbusterSectionSkins
{
    public static void install()
    {
        BlockbusterSection.skinResolver = BlockbusterSectionSkins::getSkin;
    }

    private static ResourceLocation getSkin(String key, Model model)
    {
        ResourceLocation skin = firstSkin(ClientProxy.skins(key + "/skins"));

        return skin != null ? skin : firstSkin(ClientProxy.skins(model.skins + "/skins"));
    }

    private static ResourceLocation firstSkin(FolderEntry folder)
    {
        if (folder == null)
        {
            return null;
        }

        for (AbstractEntry skinEntry : folder.getEntries())
        {
            if (skinEntry instanceof FileEntry)
            {
                return ((FileEntry) skinEntry).resource;
            }
        }

        return null;
    }
}
