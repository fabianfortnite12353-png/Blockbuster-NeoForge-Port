package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.RecordingEditorRefresh;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.recording.PacketFramesLoad;
import mchorse.blockbuster.network.common.recording.PacketRequestRecording;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.network.ClientMessageHandler;
import mchorse.mclib.utils.Consumers;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class ClientHandlerFramesLoad extends ClientMessageHandler<PacketFramesLoad>
{
    private static final Consumers<Record> consumers = new Consumers<Record>();

    @Override
    public void run(LocalPlayer player, PacketFramesLoad message)
    {
        Record record = null;

        if (message.getState() == PacketFramesLoad.State.LOAD)
        {
            record = new Record(message.filename);
            record.frames = message.frames;
            record.preDelay = message.preDelay;
            record.postDelay = message.postDelay;

            ClientProxy.manager.records.put(message.filename, record);

            RecordingEditorRefresh.reselectRecord(record);
        }
        else if (message.getState() == PacketFramesLoad.State.NOCHANGES)
        {
            record = ClientProxy.manager.records.get(message.filename);
        }

        if (message.getCallbackID().isPresent())
        {
            consumers.consume(message.getCallbackID().get(), record);
        }
    }

    public static int registerConsumer(Consumer<Record> consumer)
    {
        return consumers.register(consumer);
    }

    public static void requestRecording(String filename, @Nullable Consumer<Record> consumer)
    {
        if (consumer != null)
        {
            int id = registerConsumer(consumer);

            Dispatcher.sendToServer(new PacketRequestRecording(filename, id));
        }
        else
        {
            Dispatcher.sendToServer(new PacketRequestRecording(filename));
        }
    }

    /** Fire-and-forget overload of {@link #requestRecording(String, Consumer)}. */
    public static void requestRecording(String filename)
    {
        requestRecording(filename, null);
    }
}
