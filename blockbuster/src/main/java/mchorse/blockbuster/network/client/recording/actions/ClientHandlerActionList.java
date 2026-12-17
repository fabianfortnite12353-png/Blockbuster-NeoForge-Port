package mchorse.blockbuster.network.client.recording.actions;

import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.network.common.recording.actions.PacketActionList;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerActionList extends ClientMessageHandler<PacketActionList>
{
    @Override
    public void run(LocalPlayer player, PacketActionList message)
    {
        if (BlockbusterClient.panels.recordingEditorPanel != null)
        {
            BlockbusterClient.panels.recordingEditorPanel.addRecords(message.records);
        }
    }
}
