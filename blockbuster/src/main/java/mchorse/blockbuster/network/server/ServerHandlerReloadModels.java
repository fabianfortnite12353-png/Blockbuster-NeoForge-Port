package mchorse.blockbuster.network.server;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.network.common.PacketReloadModels;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerReloadModels extends ServerMessageHandler<PacketReloadModels>
{
    @Override
    public void run(ServerPlayer player, PacketReloadModels message)
    {
        if (player.hasPermissions(OpHelper.VANILLA_OP_LEVEL))
        {
            reload(message.force);
            Blockbuster.l10n.success(player, "model.reload");
        }
        else
        {
            Blockbuster.l10n.error(player, "model.reload");
        }
    }

    public static boolean handle(boolean permitted, boolean force)
    {
        if (permitted)
        {
            reload(force);

            return true;
        }

        return false;
    }

    private static void reload(boolean force)
    {
        Blockbuster.reloadServerModels(force);
    }
}
