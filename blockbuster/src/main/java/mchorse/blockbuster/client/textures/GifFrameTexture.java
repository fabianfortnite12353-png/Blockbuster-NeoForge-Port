package mchorse.blockbuster.client.textures;

import com.mojang.blaze3d.platform.NativeImage;
import mchorse.blockbuster.client.compat.iris.IrisPbrGifBridge;
import mchorse.blockbuster.client.compat.iris.PbrFramePacker;
import mchorse.blockbuster.utils.mclib.GifFolder;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class GifFrameTexture extends DynamicTexture
{
    public GifFolder file;
    public int index;

    /** Lazily built companion maps; see {@link #getPbrTexture(int)}. */
    private DynamicTexture normal;
    private DynamicTexture specular;
    private boolean pbrBuilt;

    public GifFrameTexture(GifFolder file, int index)
    {
        super(NativeImages.fromBufferedImage(file.gif.getFrame(index)));

        this.file = file;
        this.index = index;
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
            int[] packed = PbrFramePacker.packFrame(this.file, this.index);

            if (packed == null)
            {
                return;
            }

            int width = this.file.gif.getFrame(this.index).getWidth();
            int height = this.file.gif.getFrame(this.index).getHeight();

            this.normal = new DynamicTexture(NativeImages.fromArgb(
                PbrFramePacker.segment(packed, PbrFramePacker.NORMAL, width, height), width, height));
            this.specular = new DynamicTexture(NativeImages.fromArgb(
                PbrFramePacker.segment(packed, PbrFramePacker.SPECULAR, width, height), width, height));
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
