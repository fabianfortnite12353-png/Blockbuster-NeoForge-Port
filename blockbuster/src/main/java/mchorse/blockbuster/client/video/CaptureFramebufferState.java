package mchorse.blockbuster.client.video;

public class CaptureFramebufferState
{
    private final FramebufferGl gl;

    private boolean swapped;
    private boolean subsResized;
    private Object saved;
    private int savedWidth;
    private int savedHeight;
    private Object capture;
    private int captureWidth;
    private int captureHeight;

    public CaptureFramebufferState(FramebufferGl gl)
    {
        this.gl = gl;
    }

    public boolean isSwapped()
    {
        return this.swapped;
    }

    /** Whether the world sub-buffers are currently sized for capture. */
    public boolean isSubFramebuffersResized()
    {
        return this.subsResized;
    }

    public void begin(Object captureFramebuffer, int width, int height)
    {
        if (this.swapped)
        {
            return;
        }

        this.saved = this.gl.currentTarget();
        this.savedWidth = this.gl.width(this.saved);
        this.savedHeight = this.gl.height(this.saved);
        this.capture = captureFramebuffer;
        this.captureWidth = width;
        this.captureHeight = height;

        this.gl.setTarget(this.capture);
        this.resizeIfNeeded(this.capture, width, height);

        /* All six WorldRenderer sub-buffers move in lockstep or outlines,
         * translucency, particles, weather and clouds render at the wrong size
         * (and the fabulous depth copies blit between mismatched rects). */
        for (Object sub : this.gl.subFramebuffers())
        {
            this.resizeIfNeeded(sub, width, height);
        }

        this.subsResized = true;

        this.gl.beginWrite(this.capture);
        this.swapped = true;
    }

    public void restore()
    {
        if (!this.swapped)
        {
            return;
        }

        this.swapped = false;

        this.gl.setTarget(this.saved);
        this.gl.beginWrite(this.saved);
        this.gl.draw(this.capture, this.savedWidth, this.savedHeight);
    }

    public void release()
    {
        this.restore();

        if (!this.subsResized)
        {
            return;
        }

        this.subsResized = false;

        Object target = this.gl.currentTarget();
        int width = this.gl.width(target);
        int height = this.gl.height(target);

        for (Object sub : this.gl.subFramebuffers())
        {
            this.resizeIfNeeded(sub, width, height);
        }
    }

    /** Resize only when the target is not already that size (per-frame safety). */
    private void resizeIfNeeded(Object framebuffer, int width, int height)
    {
        if (this.gl.width(framebuffer) == width && this.gl.height(framebuffer) == height)
        {
            return;
        }

        this.gl.resize(framebuffer, width, height);
    }
}
