package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.recording.FramesUpload;
import mchorse.blockbuster.network.common.recording.PacketFramesChunk;
import mchorse.blockbuster.network.common.recording.PacketPlayerRecording;
import mchorse.blockbuster.recording.RecordRecorder;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerPlayerRecording extends ClientMessageHandler<PacketPlayerRecording>
{
    @Override
    public void run(LocalPlayer player, PacketPlayerRecording message)
    {
        ClientProxy.recordingOverlay.setVisible(message.recording);
        ClientProxy.recordingOverlay.setCaption(message.filename, true);

        if (message.recording)
        {
            ClientProxy.manager.record(message.filename, player, Mode.FRAMES, false, false, message.offset, null);
        }
        else
        {
            if (!message.canceled)
            {
                this.sendFrames(ClientProxy.manager.recorders.get(player));
            }

            ClientProxy.manager.halt(player, false, false, message.canceled);
        }
    }

    protected void sendFrames(RecordRecorder recorder)
    {
        if (recorder == null || recorder.record == null)
        {
            return;
        }

        Record record = recorder.record;

        for (PacketFramesChunk chunk : FramesUpload.split(record.filename, record.frames, recorder.offset))
        {
            Dispatcher.sendToServer(chunk);
        }
    }
}
