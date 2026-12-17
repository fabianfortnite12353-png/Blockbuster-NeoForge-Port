package mchorse.blockbuster.client.video;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

public class VideoCapture implements MinemaBackend.Capture
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    private final VideoRecorder recorder = new VideoRecorder();

    private boolean active;

    /** The recorder this controller drives (exposed for tests / debug overlays). */
    public VideoRecorder recorder()
    {
        return this.recorder;
    }

    @Override
    public void start(VideoParams params, String ffmpegPath, boolean ffmpegAvailable, boolean encoderLog)
    {
        if (this.active)
        {
            return;
        }

        this.recorder.startRecording(params, this.frameSource(params), ffmpegPath, ffmpegAvailable, encoderLog);
        this.active = this.recorder.isRecording();

        if (this.active)
        {
            LOGGER.info("Recording started: {}x{} @ {}fps -> {} (audio: {}, ffmpeg: {})",
                params.width(), params.height(), params.fps(),
                new File(params.exportDir(), params.name()), params.hasAudio(), ffmpegAvailable);
        }
        else
        {
            LOGGER.error("Recording failed to start: {}", new File(params.exportDir(), params.name()));
        }
    }

    protected FrameSource frameSource(VideoParams params)
    {
        return FramebufferFrameSource.mainFramebuffer(params);
    }

    @Override
    public void stop()
    {
        this.active = false;

        this.recorder.stopRecording();

        LOGGER.info("Recording stopped after {} frames{}",
            this.recorder.frames(), this.recorder.hasFailed() ? " (encoder failed)" : "");
    }

    @Override
    public boolean isActive()
    {
        return this.active;
    }

    public void onFrame()
    {
        if (!ShaderPackVideoCompat.readbackAt(ShaderPackVideoCompat.Readback.WORLD_RENDER_LAST))
        {
            return;
        }

        this.captureFrame();
    }

    public void onWorldRenderEnd()
    {
        if (!ShaderPackVideoCompat.readbackAt(ShaderPackVideoCompat.Readback.AFTER_WORLD_RENDER))
        {
            return;
        }

        this.captureFrame();
    }

    private void captureFrame()
    {
        if (!this.active || !CaptureClock.canRender())
        {
            return;
        }

        this.recorder.recordFrame();

        if (!this.recorder.isRecording())
        {
            /* The recorder aborted itself (encoder died / source failure). Drop
             * out of fixed-timestep playback immediately; the panel sees
             * isRecording() == false next frame and shows the premature modal. */
            this.active = false;

            CaptureClock.stop();
        }
    }

    public void abort()
    {
        if (!this.active && !this.recorder.isRecording() && !CaptureClock.isActive()
            && !CustomResolutionCapture.isEngaged())
        {
            return;
        }

        LOGGER.warn("Aborting video recording (disconnected from world)");

        this.stop();
        CaptureClock.stop();

        CustomResolutionCapture.disengage();
    }
}
