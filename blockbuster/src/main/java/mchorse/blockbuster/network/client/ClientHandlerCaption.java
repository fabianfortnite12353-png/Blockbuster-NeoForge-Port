package mchorse.blockbuster.network.client;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.network.common.PacketCaption;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerCaption extends ClientMessageHandler<PacketCaption>
{
    @Override
    public void run(LocalPlayer player, PacketCaption message)
    {
        String caption = message.caption == null ? "" : message.caption.getString();

        ClientProxy.recordingOverlay.setVisible(!caption.isEmpty());
        ClientProxy.recordingOverlay.setCaption(caption, false);
    }
}
