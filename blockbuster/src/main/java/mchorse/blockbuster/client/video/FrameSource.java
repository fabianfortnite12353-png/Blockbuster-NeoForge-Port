package mchorse.blockbuster.client.video;

import java.nio.ByteBuffer;

public interface FrameSource
{
    void readFrame(ByteBuffer dst);
}
