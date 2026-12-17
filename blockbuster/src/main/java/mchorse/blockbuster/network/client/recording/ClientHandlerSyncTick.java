package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.network.common.recording.PacketSyncTick;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ClientHandlerSyncTick extends ClientMessageHandler<PacketSyncTick>
{
    @Override
    public void run(LocalPlayer player, PacketSyncTick message)
    {
        Entity entity = player.level().getEntity(message.id);

        if (!(entity instanceof LivingEntity actor))
        {
            return;
        }

        RecordPlayer playback = EntityUtils.getRecordPlayer(actor);

        if (playback != null && playback.record != null)
        {
            playback.tick = message.tick;

            if (!playback.playing)
            {
                playback.applyFrame(message.tick - 1, actor, false);
            }
        }
    }
}
