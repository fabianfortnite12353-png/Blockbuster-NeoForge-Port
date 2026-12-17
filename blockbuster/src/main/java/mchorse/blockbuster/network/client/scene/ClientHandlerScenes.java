package mchorse.blockbuster.network.client.scene;

import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.client.gui.dashboard.GuiBlockbusterPanels;
import mchorse.blockbuster.network.common.scene.PacketScenes;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerScenes extends ClientMessageHandler<PacketScenes>
{
    @Override
    public void run(LocalPlayer player, PacketScenes message)
    {
        GuiBlockbusterPanels dashboard = BlockbusterClient.panels;

        if (dashboard.scenePanel != null)
        {
            dashboard.scenePanel.scenes.add(message.scenes);
        }
    }
}
