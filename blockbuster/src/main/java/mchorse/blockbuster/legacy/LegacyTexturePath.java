package mchorse.blockbuster.legacy;

import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.mclib.utils.resources.VanillaTextureMoves;

public final class LegacyTexturePath
{
    /** The only namespace whose paths the flattening moved. */
    public static final String VANILLA = VanillaTextureMoves.VANILLA;

    private LegacyTexturePath()
    {}

    public static net.minecraft.resources.ResourceLocation translate(net.minecraft.resources.ResourceLocation location)
    {
        if (location == null)
        {
            return null;
        }

        String path = translate(location.getNamespace(), location.getPath());

        return path.equals(location.getPath()) ? location : net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(location.getNamespace(), path);
    }

    public static String translate(String namespace, String path)
    {
        return VanillaTextureMoves.translate(namespace, path);
    }

    public static boolean isLegacy(String namespace, String path)
    {
        return VanillaTextureMoves.isLegacy(namespace, path);
    }
}
