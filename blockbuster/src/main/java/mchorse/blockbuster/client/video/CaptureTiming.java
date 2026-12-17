package mchorse.blockbuster.client.video;

public final class CaptureTiming
{
    public static final int TICKS_PER_SECOND = 20;

    private final int fps;
    private final int heldFrames;
    private final int motionBlurLevel;

    private final int motionBlurFrames;
    private final int captureFps;
    /** Constant {@code 20f / captureFps}, for the vanilla lastFrameDuration field. */
    private final float frameDuration;

    private int heldFrame;
    /** Number of real (clock-advancing) frames emitted so far. */
    private long realCount;
    /** Integer tick accumulator in units of {@code 1 / captureFps} ticks. */
    private long numerator;
    private volatile long serverTicks;
    private volatile long consumedServerTicks;

    public CaptureTiming(int fps, int heldFrames, int motionBlurLevel)
    {
        if (fps <= 0)
        {
            throw new IllegalArgumentException("fps must be positive, got " + fps);
        }

        this.fps = fps;
        this.heldFrames = Math.max(1, heldFrames);
        this.motionBlurLevel = Math.max(0, motionBlurLevel);

        this.motionBlurFrames = 1 << this.motionBlurLevel;
        this.captureFps = fps * this.motionBlurFrames;
        this.frameDuration = (float) TICKS_PER_SECOND / this.captureFps;
    }

    public int getFps()
    {
        return this.fps;
    }

    public int getHeldFrames()
    {
        return this.heldFrames;
    }

    public int getMotionBlurLevel()
    {
        return this.motionBlurLevel;
    }

    /** Rendered sub-frames per output frame ({@code 2^motionBlurLevel}). */
    public int getMotionBlurFrames()
    {
        return this.motionBlurFrames;
    }

    /** Real, clock-advancing frames rendered per second ({@code fps << level}). */
    public int getCaptureFps()
    {
        return this.captureFps;
    }

    public float getFrameDuration()
    {
        return this.frameDuration;
    }

    public int getHeldFrame()
    {
        return this.heldFrame;
    }

    /** Real frames emitted so far (Aperture's {@code CameraExporter.frame}). */
    public long getRealCount()
    {
        return this.realCount;
    }

    /** Total whole ticks advanced since start (the recorder's serverTicks). */
    public long getServerTicks()
    {
        return this.serverTicks;
    }

    public long getConsumedServerTicks()
    {
        return this.consumedServerTicks;
    }

    public long getOwedServerTicks()
    {
        return Math.max(0L, this.serverTicks - this.consumedServerTicks);
    }

    public int claimServerTicks()
    {
        long owed = this.serverTicks - this.consumedServerTicks;

        if (owed <= 0L)
        {
            return 0;
        }

        this.consumedServerTicks += owed;

        return owed > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) owed;
    }

    public double getTickDeltaExact()
    {
        return (double) this.numerator / this.captureFps;
    }

    public Decision tick()
    {
        this.heldFrame = this.heldFrame < this.heldFrames ? this.heldFrame + 1 : 1;

        boolean real = this.heldFrame >= this.heldFrames;

        /* The output frame + sub-frame this render belongs to. For held
         * repeats realCount hasn't advanced yet, so they report the group the
         * upcoming real frame will produce. */
        int subframeIndex = (int) (this.realCount % this.motionBlurFrames);
        int outputFrameIndex = (int) (this.realCount / this.motionBlurFrames);
        boolean motionBlurSubframe = subframeIndex != 0;

        if (!real)
        {
            /* Held repeat: render again at the same game time, no advance. */
            return new Decision(0, this.currentTickDelta(), false, true, motionBlurSubframe, outputFrameIndex, subframeIndex, this.heldFrame);
        }

        /* Real frame: advance game time by exactly 20 / captureFps ticks,
         * carried as integers so a full second sums to exactly 20. */
        this.numerator += TICKS_PER_SECOND;

        int elapsed = (int) (this.numerator / this.captureFps);

        this.numerator -= (long) elapsed * this.captureFps;
        this.serverTicks += elapsed;
        this.realCount++;

        return new Decision(elapsed, this.currentTickDelta(), true, false, motionBlurSubframe, outputFrameIndex, subframeIndex, this.heldFrame);
    }

    private float currentTickDelta()
    {
        return (float) this.numerator / this.captureFps;
    }

    public static final class Decision
    {
        public final int elapsedTicks;
        public final float tickDelta;
        public final boolean canRender;
        public final boolean heldRepeat;
        public final boolean motionBlurSubframe;
        public final int outputFrameIndex;
        public final int subframeIndex;
        public final int heldFrame;

        public Decision(int elapsedTicks, float tickDelta, boolean canRender, boolean heldRepeat, boolean motionBlurSubframe, int outputFrameIndex, int subframeIndex, int heldFrame)
        {
            this.elapsedTicks = elapsedTicks;
            this.tickDelta = tickDelta;
            this.canRender = canRender;
            this.heldRepeat = heldRepeat;
            this.motionBlurSubframe = motionBlurSubframe;
            this.outputFrameIndex = outputFrameIndex;
            this.subframeIndex = subframeIndex;
            this.heldFrame = heldFrame;
        }

        @Override
        public String toString()
        {
            return "Decision{elapsed=" + this.elapsedTicks
                + ", tickDelta=" + this.tickDelta
                + ", canRender=" + this.canRender
                + ", heldRepeat=" + this.heldRepeat
                + ", motionBlurSubframe=" + this.motionBlurSubframe
                + ", outputFrame=" + this.outputFrameIndex
                + ", subframe=" + this.subframeIndex
                + ", heldFrame=" + this.heldFrame + "}";
        }
    }
}
