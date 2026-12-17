package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.network.common.recording.PacketActorPause;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ClientHandlerActorPause extends ClientMessageHandler<PacketActorPause>
{
    @Override
    public void run(LocalPlayer player, PacketActorPause message)
    {
        Entity entity = player.level().getEntity(message.id);

        if (!(entity instanceof LivingEntity actor))
        {
            return;
        }

        RecordPlayer playback = EntityUtils.getRecordPlayer(actor);

        if (playback == null)
        {
            return;
        }

        if (message.pause)
        {
            playback.pause();
        }
        else
        {
            playback.resume(message.tick);
        }

        playback.tick = message.tick;
        playback.playing = !message.pause;

        if (playback.record != null)
        {
            Record record = playback.record;

            playback.applyFrame(message.tick - 1, actor, true);

            Frame frame = record.getFrameSafe(message.tick - record.preDelay - 1);

            if (frame != null && frame.hasBodyYaw)
            {
                actor.yBodyRot = frame.bodyYaw;
            }

            actor.xOld = actor.xo = actor.getX();
            actor.yOld = actor.yo = actor.getY();
            actor.zOld = actor.zo = actor.getZ();
            actor.xRotO = actor.getXRot();
            actor.yRotO = actor.getYRot();
            actor.yHeadRotO = actor.yHeadRot;
            actor.yBodyRotO = actor.yBodyRot;
        }
    }
}
