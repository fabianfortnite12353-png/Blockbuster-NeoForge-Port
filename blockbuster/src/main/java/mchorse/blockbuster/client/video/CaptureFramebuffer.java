package mchorse.blockbuster.client.video;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;

public class CaptureFramebuffer implements FramebufferGl, CustomResolutionCapture.Swap
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    private final Minecraft mc;
    private MainTarget captureFramebuffer;
    private final CaptureFramebufferState state;

    public CaptureFramebuffer(Minecraft mc)
    {
        this.mc = mc;
        this.state = new CaptureFramebufferState(this);
    }

    /* CustomResolutionCapture.Swap */

    @Override
    public boolean prepare(int width, int height)
    {
        if (this.captureFramebuffer != null
            && (this.captureFramebuffer.width != width || this.captureFramebuffer.height != height))
        {
            this.dispose();
        }

        if (this.captureFramebuffer == null)
        {
            this.captureFramebuffer = new MainTarget(width, height);
        }

        if (this.captureFramebuffer.width != width || this.captureFramebuffer.height != height)
        {
            LOGGER.warn("The driver could not provide a {}x{} capture framebuffer (got {}x{}); recording at the window size instead",
                width, height, this.captureFramebuffer.width, this.captureFramebuffer.height);

            this.dispose();

            return false;
        }

        return true;
    }

    @Override
    public void begin(int width, int height)
    {
        if (this.captureFramebuffer == null)
        {
            this.captureFramebuffer = new MainTarget(width, height);
        }

        this.state.begin(this.captureFramebuffer, width, height);
    }

    @Override
    public void end()
    {
        this.state.restore();
    }

    /** End of recording: sub-buffers back to the window size, capture target freed. */
    @Override
    public void release()
    {
        this.state.release();
        this.dispose();
    }

    public RenderTarget captureFramebuffer()
    {
        return this.captureFramebuffer;
    }

    public void dispose()
    {
        if (this.captureFramebuffer != null)
        {
            this.captureFramebuffer.destroyBuffers();
            this.captureFramebuffer = null;
        }
    }

    @Override
    public Object currentTarget()
    {
        /* Access-widened MinecraftClient.framebuffer (see blockbuster.accesswidener). */
        return this.mc.mainRenderTarget;
    }

    @Override
    public void setTarget(Object framebuffer)
    {
        this.mc.mainRenderTarget = (RenderTarget) framebuffer;
    }

    @Override
    public List<Object> subFramebuffers()
    {
        LevelRenderer wr = this.mc.levelRenderer;
        List<Object> list = new ArrayList<>(6);

        list.add(wr.entityTarget());
        list.add(wr.getTranslucentTarget());
        list.add(wr.getItemEntityTarget());
        list.add(wr.getParticlesTarget());
        list.add(wr.getWeatherTarget());
        list.add(wr.getCloudsTarget());
        list.removeIf(fb -> fb == null);

        return list;
    }

    @Override
    public void resize(Object framebuffer, int width, int height)
    {
        ((RenderTarget) framebuffer).resize(width, height, Minecraft.ON_OSX);
    }

    @Override
    public int width(Object framebuffer)
    {
        return ((RenderTarget) framebuffer).width;
    }

    @Override
    public int height(Object framebuffer)
    {
        return ((RenderTarget) framebuffer).height;
    }

    @Override
    public void beginWrite(Object framebuffer)
    {
        ((RenderTarget) framebuffer).bindWrite(true);
    }

    @Override
    public void draw(Object framebuffer, int width, int height)
    {
        ((RenderTarget) framebuffer).blitToScreen(width, height);
    }
}
