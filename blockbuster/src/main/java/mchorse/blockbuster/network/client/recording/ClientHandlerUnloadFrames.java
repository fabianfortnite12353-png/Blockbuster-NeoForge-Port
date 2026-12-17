package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.network.common.recording.PacketUnloadFrames;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerUnloadFrames extends ClientMessageHandler<PacketUnloadFrames>
{
    @Override
    public void run(LocalPlayer player, PacketUnloadFrames message)
    {
        ClientProxy.manager.records.remove(message.filename);
    }
}
