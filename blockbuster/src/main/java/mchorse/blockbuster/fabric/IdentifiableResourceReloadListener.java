package mchorse.blockbuster.fabric;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;

public interface IdentifiableResourceReloadListener extends PreparableReloadListener
{
    ResourceLocation getFabricId();
}
