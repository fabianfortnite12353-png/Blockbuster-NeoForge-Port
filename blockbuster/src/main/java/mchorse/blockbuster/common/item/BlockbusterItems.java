package mchorse.blockbuster.common.item;

import mchorse.blockbuster.Blockbuster;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class BlockbusterItems
{
    public static ItemRegister REGISTER;
    public static ItemPlayback PLAYBACK;
    public static ItemActorConfig ACTOR_CONFIG;
    public static ItemGun GUN;

    private BlockbusterItems()
    {}

    public static synchronized void register()
    {
        if (REGISTER != null)
        {
            return;
        }

        REGISTER = register("register", new ItemRegister());
        PLAYBACK = register("playback", new ItemPlayback());
        ACTOR_CONFIG = register("actor_config", new ItemActorConfig());
        GUN = register("gun", new ItemGun());
    }

    private static <T extends Item> T register(String name, T item)
    {
        return Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, name), item);
    }
}
