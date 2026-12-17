package mchorse.blockbuster.api.formats.vox.data;

import mchorse.mclib.utils.binary.BinaryChunk;

public class VoxChunk extends BinaryChunk
{
    public int chunks;

    public VoxChunk(String id, int size, int chunks)
    {
        super(id, size);

        this.chunks = chunks;
    }

    @Override
    public String toString()
    {
        return this.id;
    }
}
