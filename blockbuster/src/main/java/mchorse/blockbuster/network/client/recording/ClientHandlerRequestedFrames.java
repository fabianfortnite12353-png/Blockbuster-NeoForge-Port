package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.RecordingEditorRefresh;
import mchorse.blockbuster.network.common.recording.PacketRequestedFrames;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ClientHandlerRequestedFrames extends ClientMessageHandler<PacketRequestedFrames>
{
    @Override
    public void run(LocalPlayer player, PacketRequestedFrames message)
    {
        Record record = new Record(message.filename);
        record.frames = message.frames;
        record.preDelay = message.preDelay;
        record.postDelay = message.postDelay;

        ClientProxy.manager.records.put(record.filename, record);

        RecordPlayer playback = this.findPlayback(player, message.id);

        if (playback != null)
        {
            playback.record = record;
        }

        RecordingEditorRefresh.reselectRecord(record);
    }

    protected RecordPlayer findPlayback(LocalPlayer player, int id)
    {
        Entity entity = player.level().getEntity(id);

        return entity instanceof LivingEntity ? EntityUtils.getRecordPlayer((LivingEntity) entity) : null;
    }
}
