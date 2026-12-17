package mchorse.blockbuster.fabric;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Optional;

public final class FabricLoader
{
    private static final FabricLoader INSTANCE = new FabricLoader();

    public static FabricLoader getInstance()
    {
        return INSTANCE;
    }

    public static boolean isModLoaded(String id)
    {
        return INSTANCE.isModLoadedInstance(id);
    }

    private boolean isModLoadedInstance(String id)
    {
        return ModList.get() != null && ModList.get().isLoaded(id);
    }

    public Path getConfigDir()
    {
        return FMLPaths.CONFIGDIR.get();
    }

    public Path getGameDir()
    {
        return FMLPaths.GAMEDIR.get();
    }

    public EnvType getEnvironmentType()
    {
        return FMLEnvironment.dist == Dist.CLIENT ? EnvType.CLIENT : EnvType.SERVER;
    }

    public boolean isDevelopmentEnvironment()
    {
        return !FMLLoader.isProduction();
    }

    public Optional<ModContainer> getModContainer(String id)
    {
        return ModList.get().getModContainerById(id).map(c -> new ModContainer(id, c.getModInfo().getVersion().toString()));
    }

    public record ModContainer(String id, String version)
    {
        public Metadata getMetadata()
        {
            return new Metadata(this.id, this.version);
        }
    }

    public record Metadata(String id, String version)
    {
        public String getId()
        {
            return this.id;
        }

        public String getName()
        {
            return this.id;
        }

        public Version getVersion()
        {
            return new Version(this.version);
        }
    }

    public record Version(String version)
    {
        public String getFriendlyString()
        {
            return this.version;
        }
    }
}
