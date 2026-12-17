package mchorse.blockbuster.client.compat.iris;

import java.io.IOException;

import mchorse.blockbuster.client.textures.GifFrameTexture;
import mchorse.blockbuster.client.textures.GifTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;

public class GifPbrTexture extends AbstractTexture
{
    /** The animated wrapper to follow; {@code null} when {@link #frame} is set. */
    public final GifTexture gif;

    /** A fixed frame, when the loader was asked about one frame in isolation. */
    public final GifFrameTexture frame;

    /** {@link PbrFramePacker#NORMAL} or {@link PbrFramePacker#SPECULAR}. */
    public final int type;

    public GifPbrTexture(GifTexture gif, int type)
    {
        this.gif = gif;
        this.frame = null;
        this.type = type;
    }

    public GifPbrTexture(GifFrameTexture frame, int type)
    {
        this.gif = null;
        this.frame = frame;
        this.type = type;
    }

    @Override
    public void load(ResourceManager manager) throws IOException
    {}

    @Override
    public int getId()
    {
        GifFrameTexture target = this.frame != null ? this.frame : (this.gif == null ? null : this.gif.currentFrameTexture());

        if (target == null)
        {
            return NOT_ASSIGNED;
        }

        AbstractTexture map = target.getPbrTexture(this.type);

        return map == null ? NOT_ASSIGNED : map.getId();
    }

    @Override
    public void close()
    {}
}
