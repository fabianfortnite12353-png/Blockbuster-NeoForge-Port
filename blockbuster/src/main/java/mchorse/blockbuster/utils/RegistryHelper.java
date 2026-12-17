package mchorse.blockbuster.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class RegistryHelper
{
    private static HolderLookup.Provider fallback;

    public static HolderLookup.Provider provider()
    {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();

        if (server != null)
        {
            return server.registryAccess();
        }

        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            HolderLookup.Provider client = clientProvider();

            if (client != null)
            {
                return client;
            }
        }

        if (fallback == null)
        {
            fallback = VanillaRegistries.createLookup();
        }

        return fallback;
    }

    private static HolderLookup.Provider clientProvider()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.level != null)
        {
            return mc.level.registryAccess();
        }

        return null;
    }
}
