package mchorse.blockbuster.network.client.recording.actions;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.RecordingEditorRefresh;
import mchorse.blockbuster.network.common.recording.actions.PacketActions;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerActions extends ClientMessageHandler<PacketActions>
{
    @Override
    public void run(LocalPlayer player, PacketActions message)
    {
        Record record = ClientProxy.manager.records.get(message.filename);

        if (record == null)
        {
            record = new Record(message.filename);
            ClientProxy.manager.records.put(message.filename, record);
        }

        record.actions = message.actions;

        if (message.open)
        {
            RecordingEditorRefresh.selectRecord(record);
        }
    }
}
