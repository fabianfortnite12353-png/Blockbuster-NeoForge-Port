package mchorse.blockbuster.capabilities;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.capabilities.recording.IRecording;
import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.scene.PacketSceneCast;
import mchorse.blockbuster.network.common.structure.PacketStructureList;
import mchorse.blockbuster.network.server.ServerHandlerStructureRequest;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.blockbuster.recording.scene.SceneLocation;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.network.IMessage;
import mchorse.blockbuster.fabric.EntityTrackingEvents;
import mchorse.blockbuster.fabric.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.BiConsumer;

public class CapabilityHandler
{
    public static final ResourceLocation RECORDING_CAP = ResourceLocation.fromNamespaceAndPath("blockbuster", "recording_capability");

    public static BiConsumer<IMessage, ServerPlayer> packetSender = Dispatcher::sendTo;

    public static void register()
    {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> playerLogsIn(handler.getPlayer()));

        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) -> playerStartsTracking(trackedEntity, player));
    }

    /**
     * When player logs in, send him his server counterpart's values.
     */
    public static void playerLogsIn(ServerPlayer player)
    {
        packetSender.accept(new PacketStructureList(ServerHandlerStructureRequest.getAllStructures()), player);

        IRecording recording = Recording.get(player);

        if (recording != null && recording.getLastScene() != null)
        {
            Scene scene = CommonProxy.scenes.get(recording.getLastScene(), player == null ? null : player.level());

            if (scene != null)
            {
                packetSender.accept(new PacketSceneCast(new SceneLocation(scene)).open(false), player);
            }
        }

        for (Scene scene : CommonProxy.scenes.getScenes().values())
        {
            scene.syncAudio(player);
        }
    }

    public static void playerStartsTracking(Entity target, ServerPlayer player)
    {
        if (target instanceof LivingEntity living)
        {
            RecordPlayer playback = EntityUtils.getRecordPlayer(living);

            if (playback != null && playback.record != null)
            {
                RecordUtils.sendRequestedRecord(target.getId(), playback.record.filename, player);
            }
        }
    }
}
