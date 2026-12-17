package mchorse.mclib.client;

import mchorse.mclib.client.gui.framework.elements.input.TexturePickerBinder;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.config.Config;
import mchorse.mclib.network.mclib.client.ClientHandlerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class McLibClientSeams
{
    private McLibClientSeams()
    {}

    private static boolean iconsRegistered;

    public static void install()
    {
        if (!iconsRegistered)
        {
            Icons.register();

            iconsRegistered = true;
        }

        TexturePickerBinder.install();

        ClientHandlerConfig.storeServerConfig = McLibClientSeams::storeServerConfig;
    }

    private static void storeServerConfig(Config config)
    {
        Minecraft mc = Minecraft.getInstance();
        Screen screen = mc == null ? null : mc.screen;

        if (config != null && screen instanceof GuiDashboard && ((GuiDashboard) screen).config != null)
        {
            ((GuiDashboard) screen).config.storeServerConfig(config);
        }
    }
}
