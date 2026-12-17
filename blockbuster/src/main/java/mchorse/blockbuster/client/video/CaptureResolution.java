package mchorse.blockbuster.client.video;

public final class CaptureResolution
{
    /** The resolved recording size plus why it is what it is. */
    public static final class Decision
    {
        private final int width;
        private final int height;
        private final boolean custom;
        private final String blocker;
        private final int requestedWidth;
        private final int requestedHeight;

        Decision(int width, int height, boolean custom, String blocker, int requestedWidth, int requestedHeight)
        {
            this.width = width;
            this.height = height;
            this.custom = custom;
            this.blocker = blocker;
            this.requestedWidth = requestedWidth;
            this.requestedHeight = requestedHeight;
        }

        /** The width the recording is made at. */
        public int width()
        {
            return this.width;
        }

        /** The height the recording is made at. */
        public int height()
        {
            return this.height;
        }

        public boolean custom()
        {
            return this.custom;
        }

        /** Why the requested size was refused, or {@code null} when it was not. */
        public String blocker()
        {
            return this.blocker;
        }

        public int requestedWidth()
        {
            return this.requestedWidth;
        }

        /** @see #requestedWidth() */
        public int requestedHeight()
        {
            return this.requestedHeight;
        }

        /** True when a request was downgraded to the window size. */
        public boolean clamped()
        {
            return this.blocker != null;
        }
    }

    private CaptureResolution()
    {}

    public static Decision resolve(int configWidth, int configHeight, int windowWidth, int windowHeight, String blocker)
    {
        int width = VideoParams.clampEven(configWidth > 0 ? configWidth : windowWidth);
        int height = VideoParams.clampEven(configHeight > 0 ? configHeight : windowHeight);

        boolean custom = width != windowWidth || height != windowHeight;

        if (custom && blocker != null)
        {
            return new Decision(windowWidth, windowHeight, false, blocker, width, height);
        }

        return new Decision(width, height, custom, null, width, height);
    }

    /** The unconditional fallback: record whatever the window is, no swap. */
    public static Decision window(int windowWidth, int windowHeight, String reason)
    {
        return new Decision(windowWidth, windowHeight, false, reason, windowWidth, windowHeight);
    }
}
