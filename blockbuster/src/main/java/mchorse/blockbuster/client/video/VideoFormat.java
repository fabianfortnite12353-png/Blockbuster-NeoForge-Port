package mchorse.blockbuster.client.video;

public enum VideoFormat
{
    /** 3 bytes/pixel, blue-green-red order (opaque video, ffmpeg {@code bgr24}). */
    BGR(3, false, "bgr24"),

    BGRA(4, true, "bgra");

    private final int bytesPerPixel;
    private final boolean alpha;
    private final String ffmpegPixFmt;

    VideoFormat(int bytesPerPixel, boolean alpha, String ffmpegPixFmt)
    {
        this.bytesPerPixel = bytesPerPixel;
        this.alpha = alpha;
        this.ffmpegPixFmt = ffmpegPixFmt;
    }

    public int bytesPerPixel()
    {
        return this.bytesPerPixel;
    }

    public boolean hasAlpha()
    {
        return this.alpha;
    }

    public String ffmpegPixFmt()
    {
        return this.ffmpegPixFmt;
    }

    /** Row-stride / total byte count for a {@code width * height} frame. */
    public int byteSize(int width, int height)
    {
        return width * height * this.bytesPerPixel;
    }
}
