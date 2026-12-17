package mchorse.blockbuster.network.server.recording;

import mchorse.blockbuster.network.common.recording.PacketRequestRecording;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerRequestRecording extends ServerMessageHandler<PacketRequestRecording>
{
    @Override
    public void run(ServerPlayer player, PacketRequestRecording message)
    {
        if (message.getCallbackID().isPresent())
        {
            this.sendRecord(message.getFilename(), player, message.getCallbackID().get());
        }
        else
        {
            this.sendRecord(message.getFilename(), player, -1);
        }
    }

    protected void sendRecord(String filename, ServerPlayer player, int callbackID)
    {
        RecordUtils.sendRecordTo(filename, player, callbackID);
    }
}
