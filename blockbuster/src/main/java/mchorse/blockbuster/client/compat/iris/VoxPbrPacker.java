package mchorse.blockbuster.client.compat.iris;

import java.util.Arrays;

import mchorse.blockbuster.api.formats.vox.data.VoxTexture;

public final class VoxPbrPacker
{
    public static final int OPTIFINE_NORMAL_FILL = -8421377;

    private VoxPbrPacker()
    {}

    public static int[] normalMap(VoxTexture texture)
    {
        return texture == null ? null : fill(pixels(texture), PbrFramePacker.NORMAL_FILL);
    }

    public static int[] specularMap(VoxTexture texture)
    {
        return texture == null ? null : fill(pixels(texture), texture.specular);
    }

    public static int pixels(VoxTexture texture)
    {
        return texture == null ? 0 : texture.getWidth() * texture.getHeight();
    }

    private static int[] fill(int size, int value)
    {
        int[] out = new int[Math.max(size, 0)];

        Arrays.fill(out, value);

        return out;
    }
}
