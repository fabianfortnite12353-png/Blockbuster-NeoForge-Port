package mchorse.aperture.network.client;

import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraAPI;
import mchorse.aperture.camera.destination.ClientDestination;
import mchorse.aperture.camera.destination.ServerDestination;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.aperture.client.gui.GuiProfilesManager;
import mchorse.aperture.network.common.PacketCameraProfileList;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerCameraProfileList extends ClientMessageHandler<PacketCameraProfileList>
{
    @Override
    public void run(LocalPlayer player, PacketCameraProfileList message)
    {
        Screen current = Minecraft.getInstance().screen;

        if (current instanceof GuiCameraEditor)
        {
            GuiProfilesManager manager = ((GuiCameraEditor) current).profiles;

            for (String filename : CameraAPI.getClientProfiles())
            {
                manager.addProfile(new ClientDestination(filename));
            }

            for (String profile : message.cameras)
            {
                manager.addProfile(new ServerDestination(profile));
            }

            manager.profiles.filter("", true);
            manager.profiles.list.sort();

            if (ClientProxy.control.currentProfile == null)
            {
                manager.selectFirstAvailable(manager.profiles.list.getIndex());
            }
        }
    }
}
