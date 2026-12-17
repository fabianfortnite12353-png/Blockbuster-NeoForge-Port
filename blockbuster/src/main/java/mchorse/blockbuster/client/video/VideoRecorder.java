package mchorse.blockbuster.client.video;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.ByteBuffer;

public class VideoRecorder
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    private boolean recording;
    private boolean failed;
    private VideoParams params;
    private FrameSource source;
    private FrameSink sink;
    private FrameQueue queue;

    /** Direct staging buffer handed to the GL readback; sized to one frame. */
    private ByteBuffer scratch;

    private int frames;

    public boolean isRecording()
    {
        return this.recording;
    }

    public boolean hasFailed()
    {
        return this.failed;
    }

    public VideoParams params()
    {
        return this.params;
    }

    /** Output frames handed to the sink pipeline so far. */
    public int frames()
    {
        return this.frames;
    }

    public void startRecording(VideoParams params, FrameSource source, String ffmpegPath, boolean ffmpegAvailable, boolean encoderLog)
    {
        if (this.recording)
        {
            return;
        }

        this.params = params;
        this.source = source;
        this.failed = false;
        this.frames = 0;

        int size = params.frameByteSize();

        try
        {
            this.sink = SinkFactory.select(params, ffmpegPath, ffmpegAvailable, encoderLog);
            this.sink.begin(params.width(), params.height(), params.format());
        }
        catch (IOException e)
        {
            LOGGER.error("Failed to open video sink; aborting recording", e);

            this.sink = null;
            this.failed = true;

            return;
        }

        this.queue = new FrameQueue(this.sink, VideoConfig.ENCODER_QUEUE_CAPACITY, size);
        this.queue.start();

        this.scratch = ByteBuffer.allocateDirect(size);

        this.recording = true;
    }

    public void recordFrame()
    {
        if (!this.recording)
        {
            return;
        }

        try
        {
            this.scratch.clear();
            this.source.readFrame(this.scratch);
            this.scratch.flip();

            if (this.scratch.remaining() != this.params.frameByteSize())
            {
                LOGGER.error("Frame source produced {} bytes, expected {}; stopping recording",
                    this.scratch.remaining(), this.params.frameByteSize());

                this.failed = true;
                this.stopRecording();

                return;
            }

            if (!this.submit(this.scratch))
            {
                this.failed = true;
                this.stopRecording();

                return;
            }

            this.frames++;
        }
        catch (Exception e)
        {
            LOGGER.error("Frame capture failed", e);

            this.failed = true;
            this.stopRecording();
        }
    }

    private boolean submit(ByteBuffer frame)
    {
        try
        {
            return this.queue.submit(frame);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();

            return false;
        }
    }

    public void stopRecording()
    {
        if (!this.recording)
        {
            return;
        }

        this.recording = false;
        this.source = null;
        this.scratch = null;

        if (this.queue != null)
        {
            this.queue.stop();

            if (this.queue.error() != null)
            {
                this.failed = true;
            }

            this.queue = null;
        }

        try
        {
            if (this.sink != null)
            {
                this.sink.end();
            }
        }
        catch (IOException e)
        {
            LOGGER.warn("Failed to finalize video sink", e);

            this.failed = true;
        }
        finally
        {
            this.sink = null;
        }
    }
}
