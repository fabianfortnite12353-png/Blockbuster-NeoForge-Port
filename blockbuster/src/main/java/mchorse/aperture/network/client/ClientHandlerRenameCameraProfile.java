package mchorse.aperture.network.client;

import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.destination.ServerDestination;
import mchorse.aperture.network.common.PacketRenameCameraProfile;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerRenameCameraProfile extends ClientMessageHandler<PacketRenameCameraProfile>
{
    @Override
    public void run(LocalPlayer player, PacketRenameCameraProfile message)
    {
        ClientProxy.getCameraEditor().profiles.rename(new ServerDestination(message.from), message.to);
    }
}
