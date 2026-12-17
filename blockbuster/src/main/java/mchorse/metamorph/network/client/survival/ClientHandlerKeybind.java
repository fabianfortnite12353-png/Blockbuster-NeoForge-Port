package mchorse.metamorph.network.client.survival;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.survival.PacketKeybind;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerKeybind extends ClientMessageHandler<PacketKeybind>
{
    @Override
    public void run(LocalPlayer player, PacketKeybind message)
    {
        IMorphing morphing = Morphing.get(player);

        if (morphing != null)
        {
            morphing.keybind(message.index, message.keybind);
        }
    }
}
