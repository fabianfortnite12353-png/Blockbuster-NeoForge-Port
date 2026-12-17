package mchorse.blockbuster.aperture.network.client;

import mchorse.aperture.camera.destination.ServerDestination;
import mchorse.aperture.network.common.PacketCameraProfileList;
import mchorse.blockbuster.aperture.gui.GuiPlayback;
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

        if (current instanceof GuiPlayback)
        {
            GuiPlayback gui = (GuiPlayback) current;

            for (String filename : message.cameras)
            {
                gui.addDestination(new ServerDestination(filename));
            }

            gui.profiles.sort();
            gui.selectCurrent();
        }
    }
}
