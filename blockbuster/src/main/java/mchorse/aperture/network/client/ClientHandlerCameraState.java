package mchorse.aperture.network.client;

import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.destination.AbstractDestination;
import mchorse.aperture.camera.destination.ClientDestination;
import mchorse.aperture.network.common.PacketCameraState;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerCameraState extends ClientMessageHandler<PacketCameraState>
{
    @Override
    public void run(LocalPlayer player, PacketCameraState message)
    {
        if (message.toPlay)
        {
            AbstractDestination destination = AbstractDestination.create(message.filename);

            if (destination instanceof ClientDestination)
            {
                new ClientDestination(message.filename).load();
            }

            if (message.filename.isEmpty())
            {
                ClientProxy.runner.start(ClientProxy.control.currentProfile);
            }
            else
            {
                CameraProfile profile = ClientProxy.control.getProfile(destination);

                if (profile == null)
                {
                    ClientProxy.runner.start(ClientProxy.control.currentProfile);
                }
                else
                {
                    ClientProxy.runner.start(profile);
                }
            }
        }
        else
        {
            ClientProxy.runner.stop();
        }
    }
}
