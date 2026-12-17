package mchorse.blockbuster.client.video;

import java.io.File;

public final class VideoParams
{
    static final String MOTION_BLUR_FILTER = ",tblend=all_mode=average,framestep=2";

    static final String BASE_FILTER = "vflip";

    private final int width;
    private final int height;
    private final int fps;
    private final int motionBlur;
    private final int heldFrames;
    private final VideoFormat format;
    private final File exportDir;
    private final String name;
    private final File audioTrack;

    public VideoParams(int width, int height, int fps, int motionBlur, int heldFrames,
        VideoFormat format, File exportDir, String name, File audioTrack)
    {
        this.width = clampEven(width);
        this.height = clampEven(height);
        this.fps = Math.max(1, fps);
        this.motionBlur = Math.max(0, motionBlur);
        this.heldFrames = Math.max(1, heldFrames);
        this.format = format == null ? VideoFormat.BGR : format;
        this.exportDir = exportDir;
        this.name = name;
        this.audioTrack = audioTrack;
    }

    public static int clampEven(int value)
    {
        int v = Math.max(2, value);

        return v - (v & 1);
    }

    public int width()
    {
        return this.width;
    }

    public int height()
    {
        return this.height;
    }

    public int fps()
    {
        return this.fps;
    }

    public int motionBlur()
    {
        return this.motionBlur;
    }

    public int heldFrames()
    {
        return this.heldFrames;
    }

    public VideoFormat format()
    {
        return this.format;
    }

    public File exportDir()
    {
        return this.exportDir;
    }

    public String name()
    {
        return this.name;
    }

    public File audioTrack()
    {
        return this.audioTrack;
    }

    public boolean hasAudio()
    {
        return this.audioTrack != null;
    }

    /** Bytes in one frame ({@code width * height * bytesPerPixel}). */
    public int frameByteSize()
    {
        return this.format.byteSize(this.width, this.height);
    }

    public float captureFrameRate()
    {
        return this.fps * (1 << this.motionBlur);
    }

    public String filters()
    {
        StringBuilder sb = new StringBuilder(BASE_FILTER);

        for (int i = 0; i < this.motionBlur; i++)
        {
            sb.append(MOTION_BLUR_FILTER);
        }

        return sb.toString();
    }
}
