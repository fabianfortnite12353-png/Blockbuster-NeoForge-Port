package mchorse.blockbuster.aperture.network.server;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.aperture.network.common.PacketAudioShift;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerAudioShift extends ServerMessageHandler<PacketAudioShift>
{
    @Override
    public void run(ServerPlayer player, PacketAudioShift message)
    {
        Scene scene = message.get(player.level());

        if (scene != null)
        {
            scene.setAudioShift(message.shift);

            try
            {
                CommonProxy.scenes.save(scene.getId(), scene, false);
            }
            catch (Exception e)
            {}
        }
    }
}
