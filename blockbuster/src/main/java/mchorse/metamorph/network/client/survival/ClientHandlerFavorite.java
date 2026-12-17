package mchorse.metamorph.network.client.survival;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.survival.PacketFavorite;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerFavorite extends ClientMessageHandler<PacketFavorite>
{
    @Override
    public void run(LocalPlayer player, PacketFavorite message)
    {
        IMorphing morphing = Morphing.get(player);

        if (morphing != null)
        {
            morphing.favorite(message.index);
        }
    }
}
