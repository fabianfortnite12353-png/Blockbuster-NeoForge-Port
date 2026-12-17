package mchorse.blockbuster.network.client;

import mchorse.blockbuster.common.GuiHandler;
import mchorse.blockbuster.network.common.PacketOpenGui;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerOpenGui extends ClientMessageHandler<PacketOpenGui>
{
    @Override
    public void run(LocalPlayer player, PacketOpenGui message)
    {
        GuiHandler.route(message.id, message.x, message.y, message.z);
    }
}
