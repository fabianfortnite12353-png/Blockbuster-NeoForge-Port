package mchorse.blockbuster.network.client.scene;

import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.client.gui.dashboard.GuiBlockbusterPanels;
import mchorse.blockbuster.client.gui.dashboard.panels.scene.GuiScenePanel;
import mchorse.blockbuster.network.common.scene.PacketSceneCast;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerSceneCast extends ClientMessageHandler<PacketSceneCast>
{
    @Override
    public void run(LocalPlayer player, PacketSceneCast message)
    {
        GuiBlockbusterPanels panels = BlockbusterClient.panels;

        if (panels.scenePanel == null)
        {
            return;
        }

        GuiDashboard dashboard = GuiDashboard.get();
        Screen screen = this.getCurrentScreen();

        boolean opened = message.open && screen == null;

        if (opened)
        {
            panels.scenePanel.openScene(message.location);
        }
        else if (screen == dashboard)
        {
            panels.scenePanel.setScene(message.location);
        }
        else
        {
            panels.scenePanel.set(message.location);
        }

        if (opened && dashboard != null)
        {
            dashboard.panels.setPanel(panels.scenePanel);

            this.displayScreen(dashboard);
        }
    }

    protected Screen getCurrentScreen()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null ? null : mc.screen;
    }

    protected void displayScreen(Screen screen)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null)
        {
            mc.setScreen(screen);
        }
    }
}
