package mchorse.metamorph.network.client;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.network.common.PacketBlacklist;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerBlacklist extends ClientMessageHandler<PacketBlacklist>
{
    @Override
    public void run(LocalPlayer player, PacketBlacklist message)
    {
        MorphManager.INSTANCE.setActiveBlacklist(player.level(), message.blacklist);
    }
}
