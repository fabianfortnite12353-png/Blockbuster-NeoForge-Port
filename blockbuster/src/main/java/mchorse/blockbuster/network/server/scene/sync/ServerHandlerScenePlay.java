package mchorse.blockbuster.network.server.scene.sync;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.network.common.scene.sync.PacketScenePlay;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerScenePlay extends ServerMessageHandler<PacketScenePlay>
{
    @Override
    public void run(ServerPlayer player, PacketScenePlay message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        Scene scene = message.get(player.level());

        if (scene == null)
        {
            Blockbuster.LOGGER.warn("PacketScenePlay for missing scene '{}' - ignoring", message.location.getFilename());

            return;
        }

        if (message.isPlay())
        {
            if (!scene.playing)
            {
                scene.spawn(message.tick);
            }

            scene.resume(message.tick);
        }
        else if (message.isStop())
        {
            scene.stopPlayback(true);
        }
        else if (message.isPause())
        {
            scene.pause();
        }
        else if (message.isStart())
        {
            scene.spawn(message.tick);
        }
        else if (message.isRestart())
        {
            scene.reload(message.tick);
        }
    }
}
