package mchorse.aperture.network.client;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraControl;
import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.destination.ServerDestination;
import mchorse.aperture.network.common.PacketCameraProfile;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.GameType;

public class ClientHandlerCameraProfile extends ClientMessageHandler<PacketCameraProfile>
{
    @Override
    public void run(LocalPlayer player, PacketCameraProfile message)
    {
        CameraProfile profile = message.profile;

        profile.setDestination(new ServerDestination(message.filename));
        profile.dirty = false;

        ClientProxy.getCameraEditor().profiles.addProfile(profile);

        if (message.play)
        {
            ClientProxy.runner.start(ClientProxy.control.currentProfile);
        }

        if (CameraControl.getGameMode() != GameType.ADVENTURE)
        {
            Aperture.l10n.success(player, "profile.load", message.filename);
        }
    }
}
