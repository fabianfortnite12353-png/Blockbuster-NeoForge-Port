package mchorse.blockbuster.network.server.recording;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.network.common.recording.PacketFramesOverwrite;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.network.mclib.Dispatcher;
import net.minecraft.server.level.ServerPlayer;
import java.io.IOException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerHandlerFramesOverwrite extends ServerMessageHandler<PacketFramesOverwrite>
{
    private static Map<OverwriteIdentifier, List<Frame>> overwriteQueue = new HashMap<>();

    public static void clearQueue()
    {
        overwriteQueue.clear();
    }

    @Override
    public void run(ServerPlayer player, PacketFramesOverwrite packet)
    {
        Result result = this.process(packet);

        if (result.answer != null)
        {
            this.sendAnswer(packet, player, result.answer, result.status);
        }
    }

    public Result process(PacketFramesOverwrite packet)
    {
        Record targetRecord;
        IKey answer = null;
        boolean status = false;

        if (packet.frames.isEmpty())
        {
            System.out.println("Received an empty chunk...");

            return new Result(null, false);
        }

        try
        {
            targetRecord = CommonProxy.manager.get(packet.filename);

            if (targetRecord == null)
            {
                return new Result(IKey.format("blockbuster.error.recording.not_found", packet.filename), false);
            }
        }
        catch (Exception e)
        {
            return new Result(IKey.lang("blockbuster.gui.director.rotation_filter.record_save_error"), false);
        }

        OverwriteIdentifier key = null;

        OverwriteIdentifier targetKey = new OverwriteIdentifier(packet.getFrom(), packet.getTo(), packet.filename);

        for (Map.Entry<OverwriteIdentifier, List<Frame>> entry : overwriteQueue.entrySet())
        {
            if (entry.getKey().equals(targetKey))
            {
                key = entry.getKey();

                break;
            }
        }

        if (key == null)
        {
            key = targetKey;

            overwriteQueue.put(key, new ArrayList<>());
        }

        List<Frame> frames = overwriteQueue.get(key);

        if (this.insertChunk(packet.frames, packet.getIndex(), frames))
        {
            if (frames.size() == (key.toTick - key.fromTick) + 1 && !frames.contains(null))
            {
                if (key.toTick >= targetRecord.frames.size())
                {
                    status = false;
                    answer = IKey.lang("blockbuster.gui.director.rotation_filter.record_save_error");

                    System.out.println("toTick " + key.toTick + " out of range of record frames size.");
                }
                else
                {
                    for (int i = key.fromTick; i <= key.toTick; i++)
                    {
                        targetRecord.frames.set(i, frames.get(i - key.fromTick));
                    }

                    try
                    {
                        status = RecordUtils.saveRecord(targetRecord);
                        answer = IKey.lang(status
                            ? "blockbuster.gui.director.rotation_filter.success"
                            : "blockbuster.gui.director.rotation_filter.record_save_error");
                    }
                    catch (IOException e)
                    {
                        status = false;
                        answer = IKey.lang("blockbuster.gui.director.rotation_filter.record_save_error");

                        e.printStackTrace();
                    }
                }

                overwriteQueue.remove(key);
            }
        }
        else
        {
            status = false;
            answer = IKey.lang("blockbuster.gui.director.rotation_filter.frame_chunk_error");

            overwriteQueue.remove(key);
        }

        return new Result(answer, status);
    }

    /** Outcome of {@link #process(PacketFramesOverwrite)}. */
    public static final class Result
    {
        public final IKey answer;
        public final boolean status;

        public Result(IKey answer, boolean status)
        {
            this.answer = answer;
            this.status = status;
        }
    }

    private void sendAnswer(PacketFramesOverwrite packet, ServerPlayer player, IKey message, boolean status)
    {
        if (packet.getCallbackID().isPresent())
        {
            Dispatcher.sendTo(packet.getAnswer(new AbstractMap.SimpleEntry<>(message, status)), player);
        }
    }

    protected boolean insertChunk(List<Frame> chunk, int targetIndex, List<Frame> frames)
    {
        if (targetIndex > frames.size())
        {
            Frame[] nulls = new Frame[targetIndex - frames.size()];

            frames.addAll(Arrays.asList(nulls));
            frames.addAll(chunk);
        }
        else if (targetIndex == frames.size())
        {
            frames.addAll(chunk);
        }
        else
        {
            int i = targetIndex;

            while (i < frames.size() && i < targetIndex + chunk.size())
            {
                if (frames.get(i) != null)
                {
                    break;
                }

                i++;
            }

            /* if the part in frames only contains nulls insert chunk */
            if (i == targetIndex + chunk.size())
            {
                for (int j = targetIndex; j < targetIndex + chunk.size(); j++)
                {
                    frames.set(j, chunk.get(j - targetIndex));
                }
            }
            else
            {
                /* the chunk doesn't fit in the slot because there are non null values */
                return false;
            }
        }

        return true;
    }

    /**
     * Identifier of which record should get the specified ticks overwritten.
     */
    static class OverwriteIdentifier
    {
        /** From tick to overwrite */
        int fromTick;
        /** To tick (inclusive) to overwrite to */
        int toTick;
        String filename;

        /** Sorts from and to. */
        public OverwriteIdentifier(int from, int to, String filename)
        {
            this.fromTick = Math.min(from, to);
            this.toTick = Math.max(from, to);
            this.filename = filename;
        }

        @Override
        public boolean equals(Object obj)
        {
            if (obj instanceof OverwriteIdentifier)
            {
                OverwriteIdentifier framesOverwrite = (OverwriteIdentifier) obj;

                return framesOverwrite.filename.equals(this.filename)
                    && framesOverwrite.fromTick == this.fromTick
                    && framesOverwrite.toTick == this.toTick;
            }

            return false;
        }
    }
}
