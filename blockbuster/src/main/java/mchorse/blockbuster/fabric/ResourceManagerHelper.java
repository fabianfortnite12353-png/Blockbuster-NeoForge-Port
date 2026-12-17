package mchorse.blockbuster.fabric;

import net.minecraft.server.packs.PackType;

import java.util.ArrayList;
import java.util.List;

public final class ResourceManagerHelper
{
    static final List<IdentifiableResourceReloadListener> CLIENT = new ArrayList<>();
    static final List<IdentifiableResourceReloadListener> SERVER = new ArrayList<>();

    private final PackType type;

    private ResourceManagerHelper(PackType type)
    {
        this.type = type;
    }

    public static ResourceManagerHelper get(PackType type)
    {
        return new ResourceManagerHelper(type);
    }

    public void registerReloadListener(IdentifiableResourceReloadListener listener)
    {
        (this.type == PackType.CLIENT_RESOURCES ? CLIENT : SERVER).add(listener);
    }
}
