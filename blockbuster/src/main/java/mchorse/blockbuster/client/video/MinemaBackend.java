package mchorse.blockbuster.client.video;

import mchorse.aperture.camera.minema.MinemaIntegration;
import mchorse.aperture.camera.minema.RecordingFilename;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.mclib.client.gui.utils.GuiUtils;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.function.Supplier;

public class MinemaBackend implements MinemaIntegration.Backend
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    public static Supplier<File> audioResolver = () -> null;

    public interface Capture
    {
        void start(VideoParams params, String ffmpegPath, boolean ffmpegAvailable, boolean encoderLog);

        void stop();

        boolean isActive();
    }

    public static Capture capture = new Capture()
    {
        private boolean active;

        @Override
        public void start(VideoParams params, String ffmpegPath, boolean ffmpegAvailable, boolean encoderLog)
        {
            this.active = true;

            LOGGER.info("Recording started: {}x{} @ {}fps -> {} (audio: {})",
                params.width(), params.height(), params.fps(),
                new File(params.exportDir(), params.name()), params.hasAudio());
        }

        @Override
        public void stop()
        {
            this.active = false;

            LOGGER.info("Recording stopped");
        }

        @Override
        public boolean isActive()
        {
            return this.active;
        }
    };

    private String name = "";

    /** Install this backend into the {@link MinemaIntegration} facade. */
    public static void install()
    {
        MinemaIntegration.backend = new MinemaBackend();
    }

    @Override
    public boolean isRecording()
    {
        return capture.isActive();
    }

    @Override
    public void toggleRecording(boolean state) throws Exception
    {
        if (state)
        {
            if (this.isRecording())
            {
                return;
            }

            this.start();
        }
        else
        {
            if (!this.isRecording() && !CaptureClock.isActive())
            {
                return;
            }

            this.stop();
        }
    }

    private void start()
    {
        Minecraft mc = Minecraft.getInstance();
        int windowWidth = mc.getWindow().getWidth();
        int windowHeight = mc.getWindow().getHeight();

        CaptureResolution.Decision size = resolveSize(windowWidth, windowHeight);

        VideoParams params = buildParams(this.name, this.resolveAudio(), size.width(), size.height());

        String ffmpegPath = FfmpegLocator.resolve(VideoConfig.ffmpegPath());
        boolean available = FfmpegLocator.checkAvailable(ffmpegPath);

        params.exportDir().mkdirs();

        ShaderPackVideoCompat.reportAtRecordStart(
            params.format().hasAlpha(), Blockbuster.chromaSky.get());

        CaptureClock.start(params.fps(), params.heldFrames(), params.motionBlur());

        capture.start(params, ffmpegPath, available, VideoConfig.encoderLog());
    }

    private void stop()
    {
        capture.stop();
        CaptureClock.stop();

        CustomResolutionCapture.disengage();
    }

    @Override
    public void setName(String name)
    {
        this.name = name == null ? "" : name;
    }

    @Override
    public void openMovies()
    {
        File dir = moviesDir();

        dir.mkdirs();
        GuiUtils.openFolder(dir.getAbsolutePath());
    }

    private File resolveAudio()
    {
        try
        {
            return audioResolver.get();
        }
        catch (Exception e)
        {
            LOGGER.warn("Audio resolver failed; recording without audio", e);

            return null;
        }
    }

    public static File moviesDir()
    {
        String path = VideoConfig.exportPath();

        if (path != null && !path.trim().isEmpty())
        {
            return new File(path.trim());
        }

        return BlockbusterPaths.configRoot().resolve("movies").toFile();
    }

    public static CaptureResolution.Decision resolveSize(int windowWidth, int windowHeight)
    {
        CaptureResolution.Decision decision = CaptureResolution.resolve(
            VideoConfig.width(), VideoConfig.height(), windowWidth, windowHeight,
            CustomResolutionCapture.blocker());

        if (decision.clamped())
        {
            LOGGER.warn("video.width/video.height request {}x{} but a custom capture resolution is unavailable ({}) "
                + "- recording at the window size {}x{} instead",
                decision.requestedWidth(), decision.requestedHeight(), decision.blocker(),
                decision.width(), decision.height());

            return decision;
        }

        if (decision.custom() && !CustomResolutionCapture.engage(decision.width(), decision.height()))
        {
            return CaptureResolution.window(windowWidth, windowHeight,
                "the driver refused a capture framebuffer of that size");
        }

        return decision;
    }

    public static VideoParams buildParams(String name, File audio, int width, int height)
    {
        String resolved = (name == null || name.isEmpty())
            ? RecordingFilename.timestamp(System.currentTimeMillis())
            : name;

        return new VideoParams(
            width,
            height,
            VideoConfig.frameRate(),
            VideoConfig.motionBlur(),
            VideoConfig.heldFrames(),
            VideoConfig.alpha() ? VideoFormat.BGRA : VideoFormat.BGR,
            moviesDir(),
            resolved,
            audio
        );
    }
}
