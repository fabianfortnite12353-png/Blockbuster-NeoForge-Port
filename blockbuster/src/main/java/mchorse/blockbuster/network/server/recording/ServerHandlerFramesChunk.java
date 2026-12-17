package mchorse.blockbuster.network.server.recording;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.network.common.recording.PacketFramesChunk;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.FrameChunk;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.level.ServerPlayer;
import java.io.IOException;
import java.util.List;

public class ServerHandlerFramesChunk extends ServerMessageHandler<PacketFramesChunk>
{
    @Override
    public void run(ServerPlayer player, PacketFramesChunk message)
    {
        Record serverRecord = CommonProxy.manager.records.get(message.filename);
        FrameChunk chunk = CommonProxy.manager.chunks.get(message.filename);

        if (serverRecord == null)
        {
            return;
        }

        if (chunk != null && (chunk.count != message.count || chunk.offset != message.offset))
        {
            Blockbuster.LOGGER.warn(
                "Dropping a stale frame-upload buffer for record '{}' ({} chunks @ offset {}) - "
                + "a new upload arrived with {} chunks @ offset {}.",
                message.filename, chunk.count, chunk.offset, message.count, message.offset);

            chunk = null;
        }

        if (chunk == null)
        {
            chunk = new FrameChunk(message.count, message.offset);

            CommonProxy.manager.chunks.put(message.filename, chunk);
        }

        chunk.add(message.index, message.frames);

        if (chunk.isFilled())
        {
            try
            {
                Recording.get(player).addRecording(message.filename, System.currentTimeMillis());

                List<Frame> compiled = chunk.compile(serverRecord.frames);

                if (!acceptUpload(compiled, serverRecord.frames, message.filename))
                {
                    CommonProxy.manager.chunks.remove(message.filename);

                    return;
                }

                serverRecord.frames = compiled;
                serverRecord.save(RecordUtils.replayFile(message.filename));
                serverRecord.fillMissingActions();

                CommonProxy.manager.chunks.remove(message.filename);
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
        }
    }

    static boolean acceptUpload(List<Frame> compiled, List<Frame> existing, String filename)
    {
        if (!compiled.isEmpty())
        {
            return true;
        }

        if (!existing.isEmpty())
        {
            Blockbuster.LOGGER.warn(
                "Refusing to overwrite record '{}' ({} frames) with an empty frame upload - "
                + "the client captured no frames for this take.",
                filename, existing.size());

            return false;
        }

        Blockbuster.LOGGER.warn(
            "Record '{}' was saved with an empty frame list - the client captured no frames for this take.",
            filename);

        return true;
    }
}
