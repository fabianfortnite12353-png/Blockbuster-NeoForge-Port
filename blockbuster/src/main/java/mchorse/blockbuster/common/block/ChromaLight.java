package mchorse.blockbuster.common.block;

import net.minecraft.world.level.block.state.BlockState;

public final class ChromaLight
{
    public static final int FULLBRIGHT = 15728880;

    private ChromaLight()
    {}

    public static boolean isFullbright(BlockState state)
    {
        return state != null && state.getBlock() instanceof BlockGreen && !(state.getBlock() instanceof BlockDimGreen);
    }

    public static int pack(boolean dim, boolean isSlab, int worldLight, int belowLight)
    {
        if (!dim)
        {
            return FULLBRIGHT;
        }

        if (worldLight == 0 && isSlab)
        {
            return belowLight;
        }

        return worldLight;
    }
}
