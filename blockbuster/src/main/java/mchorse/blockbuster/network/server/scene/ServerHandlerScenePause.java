package mchorse.blockbuster.network.server.scene;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.network.common.scene.PacketScenePause;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerScenePause extends ServerMessageHandler<PacketScenePause>
{
    @Override
    public void run(ServerPlayer player, PacketScenePause message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        if (CommonProxy.manager.recorders.containsKey(player))
        {
            if (CommonProxy.manager.cancel(player))
            {
                Blockbuster.l10n.info(player, "action.cancel");
            }
        }
        else
        {
            Scene scene = message.get(player.level());

            if (scene == null)
            {
                Blockbuster.LOGGER.warn("PacketScenePause for missing scene '{}' - ignoring", message.location.getFilename());

                return;
            }

            if (!scene.isPlaying())
            {
                scene.resume(-1);
            }
            else
            {
                scene.pause();
            }
        }
    }
}
