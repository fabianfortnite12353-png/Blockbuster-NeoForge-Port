package mchorse.blockbuster.client.video;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.nio.ByteBuffer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;

public class FramebufferFrameSource implements FrameSource
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    private final Supplier<RenderTarget> framebuffer;
    private final VideoFormat format;
    private final int width;
    private final int height;

    private boolean warnedSize;
    private boolean warnedMissing;

    public FramebufferFrameSource(Supplier<RenderTarget> framebuffer, VideoFormat format, int width, int height)
    {
        this.framebuffer = framebuffer;
        this.format = format;
        this.width = width;
        this.height = height;
    }

    public static FramebufferFrameSource mainFramebuffer(VideoParams params)
    {
        return new FramebufferFrameSource(
            () ->
            {
                Minecraft mc = Minecraft.getInstance();

                return mc == null ? null : mc.getMainRenderTarget();
            },
            params.format(), params.width(), params.height());
    }

    /** The GL pixel format the readback requests ({@code GL_BGR} / {@code GL_BGRA}). */
    public int glFormat()
    {
        return this.format.hasAlpha() ? GL12.GL_BGRA : GL12.GL_BGR;
    }

    @Override
    public void readFrame(ByteBuffer dst)
    {
        RenderTarget target = this.framebuffer.get();

        if (target == null)
        {
            if (!this.warnedMissing)
            {
                this.warnedMissing = true;

                LOGGER.warn("No framebuffer to capture from; emitting blank frames");
            }

            dst.position(dst.limit());

            return;
        }

        if (target.width != this.width || target.height != this.height)
        {
            if (!this.warnedSize)
            {
                this.warnedSize = true;

                LOGGER.warn("Framebuffer is {}x{} but the recording is {}x{} (window resized mid-recording?); emitting blank frames",
                    target.width, target.height, this.width, this.height);
            }

            dst.position(dst.limit());

            return;
        }

        /* GL_PACK_ALIGNMENT must be 1: BGR rows of a non-multiple-of-4 width are
         * otherwise padded and every row after the first is skewed. */
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, target.getColorTextureId());
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, this.glFormat(), GL11.GL_UNSIGNED_BYTE, dst);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);

        /* glGetTexImage writes through the buffer without moving its position;
         * the FrameSource contract is that the whole buffer was consumed. */
        dst.position(dst.limit());
    }
}
