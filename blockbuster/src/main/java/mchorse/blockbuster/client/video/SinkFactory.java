package mchorse.blockbuster.client.video;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SinkFactory
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    private SinkFactory()
    {}

    public static FrameSink select(VideoParams params, String ffmpegPath, boolean ffmpegAvailable, boolean encoderLog)
    {
        boolean alpha = params.format().hasAlpha();
        String video = alpha ? VideoConfig.argumentsAlpha() : VideoConfig.arguments();
        String audio = alpha ? VideoConfig.argumentsAlphaAudio() : VideoConfig.argumentsAudio();

        return select(params, ffmpegPath, ffmpegAvailable, encoderLog, video, audio);
    }

    public static FrameSink select(VideoParams params, String ffmpegPath, boolean ffmpegAvailable,
        boolean encoderLog, String videoTemplate, String audioTemplate)
    {
        if (ffmpegAvailable && !AlphaSinkPolicy.shouldFallbackToPng(params, videoTemplate))
        {
            String binary = FfmpegLocator.resolve(ffmpegPath);

            return FfmpegSink.create(params, binary, videoTemplate, audioTemplate, encoderLog);
        }

        if (!ffmpegAvailable)
        {
            LOGGER.warn("ffmpeg unavailable - capturing '{}' as a PNG sequence instead", params.name());
        }
        else
        {
            LOGGER.warn("alpha capture requested but the ffmpeg template cannot carry alpha - capturing '{}' as an RGBA PNG sequence instead", params.name());
        }

        return new PngSequenceSink(params.exportDir(), params.name());
    }
}
