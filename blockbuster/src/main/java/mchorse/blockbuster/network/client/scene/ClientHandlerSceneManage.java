package mchorse.blockbuster.network.client.scene;

import mchorse.blockbuster.network.common.scene.PacketSceneManage;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerSceneManage extends ClientMessageHandler<PacketSceneManage>
{
    @Override
    public void run(LocalPlayer player, PacketSceneManage message)
    {
    }
}
