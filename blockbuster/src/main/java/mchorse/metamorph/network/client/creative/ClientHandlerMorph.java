package mchorse.metamorph.network.client.creative;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.creative.PacketMorph;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerMorph extends ClientMessageHandler<PacketMorph>
{
    @Override
    public void run(LocalPlayer player, PacketMorph message)
    {
        IMorphing capability = Morphing.get(player);

        if (capability != null)
        {
            capability.setCurrentMorph(message.morph, player, true);
        }
    }
}
