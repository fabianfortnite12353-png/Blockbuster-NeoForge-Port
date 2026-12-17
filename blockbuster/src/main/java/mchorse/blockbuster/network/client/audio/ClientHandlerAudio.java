package mchorse.blockbuster.network.client.audio;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.video.SceneAudioTracker;
import mchorse.blockbuster.network.common.audio.PacketAudio;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerAudio extends ClientMessageHandler<PacketAudio>
{
    @Override
    public void run(LocalPlayer player, PacketAudio message)
    {
        SceneAudioTracker.accept(message.audio, message.shift);

        ClientProxy.audio.handleAudio(message.audio, message.state, message.shift, message.delay);
    }
}
