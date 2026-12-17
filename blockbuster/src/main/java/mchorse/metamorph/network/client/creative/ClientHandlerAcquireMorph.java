package mchorse.metamorph.network.client.creative;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.client.ClientMorphFlow;
import mchorse.metamorph.client.MetamorphHudWiring;
import mchorse.metamorph.network.common.creative.PacketAcquireMorph;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerAcquireMorph extends ClientMessageHandler<PacketAcquireMorph>
{
    @Override
    public void run(LocalPlayer player, PacketAcquireMorph message)
    {
        ClientMorphFlow.acquire(Morphing.get(player), MetamorphHudWiring.OVERLAY, message.morph);
    }
}
