package mchorse.blockbuster.client;

import java.io.InputStream;
import java.util.Optional;
import java.util.Set;
import mchorse.chameleon.mclib.ChameleonTree;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;

public class ActorsResourcePack implements PackResources
{
    public static final ActorsResourcePack INSTANCE = new ActorsResourcePack();

    private static final Set<String> NAMESPACES = Set.of(ActorsPack.DOMAIN, ActorsPack.HTTP, ActorsPack.HTTPS,
        ChameleonTree.DOMAIN);

    @Override
    public IoSupplier<InputStream> getRootResource(String... segments)
    {
        return null;
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation id)
    {
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String prefix, ResourceOutput consumer)
    {}

    @Override
    public Set<String> getNamespaces(PackType type)
    {
        return NAMESPACES;
    }

    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> metaReader)
    {
        return null;
    }

    private static final PackLocationInfo LOCATION = new PackLocationInfo("Blockbuster's Actor Pack", Component.literal("Blockbuster's Actor Pack"), PackSource.BUILT_IN, Optional.empty());

    @Override
    public PackLocationInfo location()
    {
        return LOCATION;
    }

    @Override
    public void close()
    {}
}
