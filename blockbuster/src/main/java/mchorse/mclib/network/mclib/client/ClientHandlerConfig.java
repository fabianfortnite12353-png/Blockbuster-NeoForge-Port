package mchorse.mclib.network.mclib.client;

import mchorse.mclib.config.Config;
import mchorse.mclib.config.ConfigManager;
import mchorse.mclib.network.ClientMessageHandler;
import mchorse.mclib.network.mclib.Dispatcher;
import mchorse.mclib.network.mclib.common.PacketConfig;
import net.minecraft.client.player.LocalPlayer;
import java.util.function.Consumer;

public class ClientHandlerConfig extends ClientMessageHandler<PacketConfig>
{
    public static Consumer<Config> storeServerConfig = config -> {};

    @Override
    public void run(LocalPlayer player, PacketConfig message)
    {
        if (message.overwrite)
        {
            ConfigManager manager = Dispatcher.configs.get();
            Config present = manager == null ? null : manager.modules.get(message.config.id);

            if (present != null)
            {
                present.copyServer(message.config);
            }
        }
        else
        {
            storeServerConfig.accept(message.config);
        }
    }
}
