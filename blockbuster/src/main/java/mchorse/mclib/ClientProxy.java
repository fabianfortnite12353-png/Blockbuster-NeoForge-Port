package mchorse.mclib;

import mchorse.mclib.client.gui.utils.KeybindConfig;
import mchorse.blockbuster.fabric.FabricLoader;

import java.io.File;

public class ClientProxy
{
    public static KeybindConfig keybinds;

    public static File configFolder;

    public static void init()
    {
        KeybindConfig config = getKeybinds();

        McLib.proxy.configs.modules.put(config.id, config);
    }

    public static KeybindConfig getKeybinds()
    {
        if (keybinds == null)
        {
            keybinds = new KeybindConfig(getConfigFolder());
        }

        return keybinds;
    }

    public static File getConfigFolder()
    {
        if (configFolder == null)
        {
            try
            {
                configFolder = FabricLoader.getInstance().getConfigDir().toFile();
            }
            catch (Exception e)
            {
                configFolder = new File(System.getProperty("java.io.tmpdir"), "mclib-config");
            }
        }

        return configFolder;
    }
}
