package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.recording.PacketPlayback;
import mchorse.blockbuster.network.common.recording.PacketRequestFrames;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ClientHandlerPlayback extends ClientMessageHandler<PacketPlayback>
{
    @Override
    public void run(LocalPlayer player, PacketPlayback message)
    {
        Entity entity = this.findEntity(player, message.id);

        if (!(entity instanceof LivingEntity actor))
        {
            return;
        }

        if (message.state)
        {
            Record record = ClientProxy.manager.getClient(message.filename);
            RecordPlayer recordPlayer = EntityUtils.getRecordPlayer(actor);

            if (recordPlayer == null)
            {
                recordPlayer = new RecordPlayer(record, Mode.FRAMES, actor);

                recordPlayer.setReplay(message.replay);

                if (message.realPlayer)
                {
                    recordPlayer.realPlayer();
                }

                EntityUtils.setRecordPlayer(actor, recordPlayer);
            }
            else
            {
                recordPlayer.setReplay(message.replay);
                recordPlayer.record = record;
                recordPlayer.realPlayer = message.realPlayer;
                recordPlayer.tick = 0;
            }

            if (record == null)
            {
                Dispatcher.sendToServer(new PacketRequestFrames(message.id, message.filename));
            }
        }
        else
        {
            EntityUtils.setRecordPlayer(actor, null);

            if (actor == Minecraft.getInstance().player)
            {
                CameraHandler.setRoll(0F, 0F);
            }
        }
    }

    protected Entity findEntity(LocalPlayer player, int id)
    {
        return player.level().getEntity(id);
    }
}
