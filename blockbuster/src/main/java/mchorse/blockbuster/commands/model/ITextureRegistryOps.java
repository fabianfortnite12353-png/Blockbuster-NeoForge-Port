package mchorse.blockbuster.commands.model;

import mchorse.mclib.utils.resources.ResourceLocation;

public interface ITextureRegistryOps
{
    Status reportStatus(ResourceLocation location);

    void clearTextures(String prefix);

    enum Status
    {
        ABSENT, LOADED, MISSING
    }

    ITextureRegistryOps NOOP = new ITextureRegistryOps()
    {
        @Override
        public Status reportStatus(ResourceLocation location)
        {
            return Status.ABSENT;
        }

        @Override
        public void clearTextures(String prefix)
        {}
    };
}
