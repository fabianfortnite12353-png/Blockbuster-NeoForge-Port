package mchorse.metamorph.network.client.survival;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.survival.PacketAcquiredMorphs;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerAcquiredMorphs extends ClientMessageHandler<PacketAcquiredMorphs>
{
    @Override
    public void run(LocalPlayer player, PacketAcquiredMorphs message)
    {
        IMorphing morphing = Morphing.get(player);

        if (morphing != null)
        {
            morphing.setAcquiredMorphs(message.morphs);
        }
    }
}
