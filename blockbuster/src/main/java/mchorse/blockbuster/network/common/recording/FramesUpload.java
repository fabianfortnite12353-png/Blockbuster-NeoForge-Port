package mchorse.blockbuster.network.common.recording;

import mchorse.blockbuster.recording.data.Frame;

import java.util.ArrayList;
import java.util.List;

public final class FramesUpload
{
    public static final int CAP = 400;

    private FramesUpload()
    {}

    public static List<PacketFramesChunk> split(String filename, List<Frame> frames, int offset)
    {
        List<PacketFramesChunk> out = new ArrayList<>();
        int cap = CAP;
        int length = frames.size();

        /* Send only one message if it's below the cap (comment says 500) */
        if (length < cap)
        {
            out.add(new PacketFramesChunk(0, 1, offset, filename, frames));

            return out;
        }

        for (int i = 0, c = (length / cap) + 1; i < c; i++)
        {
            List<Frame> chunk = new ArrayList<Frame>();

            for (int j = 0, d = length - i * cap > cap ? cap : (length % cap); j < d; j++)
            {
                chunk.add(frames.get(j + i * cap));
            }

            out.add(new PacketFramesChunk(i, c, offset, filename, chunk));
        }

        return out;
    }
}
