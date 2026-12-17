package mchorse.blockbuster.api.formats.vox.data;

import java.util.Arrays;

public class VoxTexture
{
    public static final int ROWS_LEGACY = 1;
    public static final int ROWS_SHADER = 3;

    public final int[] palette;
    public final int specular;

    public int rows = ROWS_LEGACY;

    public VoxTexture(int[] palette, int specular)
    {
        this.palette = palette;
        this.specular = specular;
    }

    public VoxTexture(int[] palette, int specular, int rows)
    {
        this(palette, specular);

        this.rows = rows;
    }

    public int getWidth()
    {
        return Math.max(this.palette.length, 1);
    }

    public int getHeight()
    {
        return Math.max(this.rows, 1);
    }

    public int[] buildPixels()
    {
        int[] tex = new int[this.getWidth() * this.getHeight()];

        for (int i = 0; i < this.palette.length; i++)
        {
            tex[i] = this.palette[i];
        }

        if (tex.length == 3 * this.palette.length)
        {
            Arrays.fill(tex, 2 * this.palette.length, tex.length, this.specular);
        }

        return tex;
    }
}
