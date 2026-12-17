package mchorse.blockbuster.compat;

import mchorse.blockbuster.fabric.FabricLoader;

public final class EmoticonsCompat
{
    public static final String MOD_ID = "emoticons";

    private EmoticonsCompat()
    {}

    public static boolean isLoaded()
    {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }
}
