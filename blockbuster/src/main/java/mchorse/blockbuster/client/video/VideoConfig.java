package mchorse.blockbuster.client.video;

import mchorse.blockbuster.Blockbuster;

public final class VideoConfig
{
    private VideoConfig()
    {}

    /* ---------------------------------------------------------------- */
    /* ---------------------------------------------------------------- */

    public static String ffmpegPath()
    {
        return Blockbuster.videoFfmpegPath.get();
    }

    public static String arguments()
    {
        return Blockbuster.videoArguments.get();
    }

    public static String argumentsAudio()
    {
        return Blockbuster.videoArgumentsAudio.get();
    }

    public static String argumentsAlpha()
    {
        return Blockbuster.videoArgumentsAlpha.get();
    }

    public static String argumentsAlphaAudio()
    {
        return Blockbuster.videoArgumentsAlphaAudio.get();
    }

    public static int width()
    {
        return Blockbuster.videoWidth.get();
    }

    public static int height()
    {
        return Blockbuster.videoHeight.get();
    }

    public static int frameRate()
    {
        return Blockbuster.videoFrameRate.get();
    }

    public static int motionBlur()
    {
        return Blockbuster.videoMotionBlur.get();
    }

    public static int heldFrames()
    {
        return Blockbuster.videoHeldFrames.get();
    }

    public static boolean alpha()
    {
        return Blockbuster.videoAlpha.get();
    }

    public static boolean audio()
    {
        return Blockbuster.videoAudio.get();
    }

    public static String exportPath()
    {
        return Blockbuster.videoExportPath.get();
    }

    public static boolean encoderLog()
    {
        return Blockbuster.videoEncoderLog.get();
    }

    public static final String DEFAULT_ARGUMENTS =
        "-f rawvideo -pix_fmt bgr24 -s %WIDTH%x%HEIGHT% -r %FPS% -i - -vf %FILTERS% -c:v libx264 -preset ultrafast -tune zerolatency -qp 18 -pix_fmt yuv420p %NAME%.mp4";

    public static final String DEFAULT_ARGUMENTS_AUDIO =
        "-f rawvideo -pix_fmt bgr24 -s %WIDTH%x%HEIGHT% -r %FPS% -i - -i %AUDIO_TRACK% -vf %FILTERS% -af apad -c:v libx264 -preset ultrafast -tune zerolatency -qp 18 -pix_fmt yuv420p -c:a aac -b:a 128k -shortest %NAME%.mp4";

    public static final String DEFAULT_ARGUMENTS_ALPHA =
        "-f rawvideo -pix_fmt bgra -s %WIDTH%x%HEIGHT% -r %FPS% -i - -vf %FILTERS% -c:v prores_ks -profile:v 4444 -pix_fmt yuva444p10le %NAME%.mov";

    public static final String DEFAULT_ARGUMENTS_ALPHA_AUDIO =
        "-f rawvideo -pix_fmt bgra -s %WIDTH%x%HEIGHT% -r %FPS% -i - -i %AUDIO_TRACK% -vf %FILTERS% -af apad -c:v prores_ks -profile:v 4444 -pix_fmt yuva444p10le -c:a aac -b:a 128k -shortest %NAME%.mov";

    public static final boolean DEFAULT_ALPHA = false;

    public static final boolean DEFAULT_AUDIO = true;

    public static final boolean DEFAULT_ENCODER_LOG = false;

    /** Default ffmpeg binary path (resolved via {@link FfmpegLocator}). */
    public static final String DEFAULT_FFMPEG_PATH = "ffmpeg";

    /** Default output frame rate. */
    public static final int DEFAULT_FRAME_RATE = 60;

    /** Default motion-blur level (0 = off; range 0..6). */
    public static final int DEFAULT_MOTION_BLUR = 0;

    /** Default held-frames count (1 = every rendered frame is an output frame). */
    public static final int DEFAULT_HELD_FRAMES = 1;

    public static final int ENCODER_QUEUE_CAPACITY = 3;
}
