package mchorse.blockbuster.client.textures;

import mchorse.blockbuster.api.formats.vox.data.VoxTexture;
import mchorse.blockbuster.client.compat.iris.IrisPbrGifBridge;
import mchorse.blockbuster.client.compat.iris.PbrFramePacker;
import mchorse.blockbuster.client.compat.iris.VoxPbrPacker;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class VoxPaletteTexture extends DynamicTexture
{
    /** The palette data these pixels were built from. */
    public final VoxTexture palette;

    /** Lazily built companion maps; see {@link #getPbrTexture(int)}. */
    private DynamicTexture normal;
    private DynamicTexture specular;
    private boolean pbrBuilt;

    public VoxPaletteTexture(VoxTexture palette)
    {
        super(NativeImages.fromArgb(palette.buildPixels(), palette.getWidth(), palette.getHeight()));

        this.palette = palette;
    }

    public DynamicTexture getPbrTexture(int type)
    {
        if (!this.pbrBuilt)
        {
            this.pbrBuilt = true;
            this.buildPbrTextures();
        }

        return type == PbrFramePacker.SPECULAR ? this.specular : this.normal;
    }

    private void buildPbrTextures()
    {
        try
        {
            int width = this.palette.getWidth();
            int height = this.palette.getHeight();

            this.normal = new DynamicTexture(
                NativeImages.fromArgb(VoxPbrPacker.normalMap(this.palette), width, height));
            this.specular = new DynamicTexture(
                NativeImages.fromArgb(VoxPbrPacker.specularMap(this.palette), width, height));
        }
        catch (Throwable t)
        {
            this.normal = null;
            this.specular = null;
        }
    }

    @Override
    public void close()
    {
        super.close();

        if (this.normal != null)
        {
            this.normal.close();
            this.normal = null;
        }

        if (this.specular != null)
        {
            this.specular.close();
            this.specular = null;
        }
    }
}
