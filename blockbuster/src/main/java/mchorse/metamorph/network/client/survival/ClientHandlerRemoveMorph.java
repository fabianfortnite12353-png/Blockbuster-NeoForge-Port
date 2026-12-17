package mchorse.metamorph.network.client.survival;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.survival.PacketRemoveMorph;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerRemoveMorph extends ClientMessageHandler<PacketRemoveMorph>
{
    @Override
    public void run(LocalPlayer player, PacketRemoveMorph message)
    {
        IMorphing morphing = Morphing.get(player);

        if (morphing != null)
        {
            morphing.remove(message.index);
        }
    }
}
