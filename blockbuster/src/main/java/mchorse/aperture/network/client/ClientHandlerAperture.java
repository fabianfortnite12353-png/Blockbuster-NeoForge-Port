package mchorse.aperture.network.client;

import mchorse.aperture.ClientProxy;
import mchorse.aperture.network.common.PacketAperture;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerAperture extends ClientMessageHandler<PacketAperture>
{
    @Override
    public void run(LocalPlayer player, PacketAperture message)
    {
        ClientProxy.server = true;
    }
}
