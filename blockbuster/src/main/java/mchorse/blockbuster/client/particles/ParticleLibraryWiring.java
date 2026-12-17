package mchorse.blockbuster.client.particles;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.blockbuster_pack.BlockbusterSection;

public final class ParticleLibraryWiring
{
    private ParticleLibraryWiring()
    {}

    public static void install()
    {
        if (ClientProxy.particles == null)
        {
            ClientProxy.particles = new BedrockLibrary(BlockbusterPaths.particles().toFile());
        }

        BlockbusterSection.particleReloader = ParticleLibraryWiring::reload;
    }

    public static void reload()
    {
        if (ClientProxy.particles != null)
        {
            ClientProxy.particles.reload();
        }
    }
}
