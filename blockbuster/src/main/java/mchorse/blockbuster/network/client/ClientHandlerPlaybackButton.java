package mchorse.blockbuster.network.client;

import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.network.common.PacketPlaybackButton;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerPlaybackButton extends ClientMessageHandler<PacketPlaybackButton>
{
    @Override
    public void run(LocalPlayer player, PacketPlaybackButton message)
    {
        CameraHandler.attach(message.location, message.scenes);
    }
}
