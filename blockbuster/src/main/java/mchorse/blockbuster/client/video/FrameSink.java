package mchorse.blockbuster.client.video;

import java.io.IOException;
import java.nio.ByteBuffer;

public interface FrameSink extends AutoCloseable
{
    void begin(int width, int height, VideoFormat format) throws IOException;

    void frame(ByteBuffer data) throws IOException;

    /** Finalize the output. Must be called exactly once; safe backend teardown. */
    void end() throws IOException;

    @Override
    default void close() throws IOException
    {
        this.end();
    }
}
