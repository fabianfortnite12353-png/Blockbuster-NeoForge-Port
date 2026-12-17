package mchorse.blockbuster.recording;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.capabilities.recording.IRecording;
import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.recording.PacketApplyFrame;
import mchorse.blockbuster.network.common.recording.PacketFramesLoad;
import mchorse.blockbuster.network.common.recording.PacketRequestedFrames;
import mchorse.blockbuster.network.common.recording.PacketUnloadFrames;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.mclib.utils.MathUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RecordUtils
{
    /**
     * String version of {@link #broadcastMessage(Component)}
     */
    public static void broadcastMessage(String message)
    {
        broadcastMessage(Component.literal(message));
    }

    /**
     * I18n formatting version of {@link #broadcastMessage(Component)}
     */
    public static void broadcastMessage(String string, Object... args)
    {
        broadcastMessage(Component.translatable(string, args));
    }

    public static void broadcastMessage(Component message)
    {
        for (ServerPlayer player : getServerPlayers())
        {
            player.sendSystemMessage(message);
        }
    }

    public static void broadcastError(String string, Object... objects)
    {
        for (ServerPlayer player : getServerPlayers())
        {
            Blockbuster.l10n.error(player, string, objects);
        }
    }

    public static void broadcastInfo(String string, Object... objects)
    {
        for (ServerPlayer player : getServerPlayers())
        {
            Blockbuster.l10n.info(player, string, objects);
        }
    }

    private static List<ServerPlayer> getServerPlayers()
    {
        if (CommonProxy.server == null)
        {
            return new ArrayList<>();
        }

        return CommonProxy.server.getPlayerList().getPlayers();
    }

    /**
     * Checks whether player recording exists
     */
    public static boolean isReplayExists(String filename)
    {
        return replayFile(filename).exists() || CommonProxy.manager.records.containsKey(filename);
    }

    /**
     * Get path to replay file (located in current world save's folder)
     */
    public static File replayFile(String filename)
    {
        return BlockbusterPaths.records(CommonProxy.saveRoot(), filename);
    }

    public static InputStream getLocalReplay(String filename)
    {
        return RecordUtils.class.getResourceAsStream(BlockbusterPaths.builtinRecordResource(filename));
    }

    /**
     * Get list of all available replays
     */
    public static List<String> getReplays()
    {
        return BlockbusterPaths.records(CommonProxy.saveRoot());
    }

    public static List<String> getReplayIterations(String replay)
    {
        List<String> list = new ArrayList<String>();
        Path root = CommonProxy.saveRoot();

        if (root == null)
        {
            return list;
        }

        File replays = BlockbusterPaths.recordsFolder(root);
        File[] files = replays.listFiles();

        if (files == null)
        {
            return list;
        }

        for (File file : files)
        {
            String name = file.getName();

            if (file.isFile() && name.startsWith(replay) && name.contains(".dat~"))
            {
                list.add(name.substring(name.indexOf("~") + 1));
            }
        }

        return list;
    }

    public static boolean playerNeedsAction(String filename, Player player)
    {
        if (RecordUtils.getLocalReplay(filename) != null)
        {
            return false;
        }

        IRecording recording = Recording.get(player);

        if (recording == null || recording.isFakePlayer())
        {
            return false;
        }

        return playerNeedsAction(recording, filename, replayFile(filename).lastModified());
    }

    public static boolean playerNeedsAction(IRecording recording, String filename, long time)
    {
        boolean has = recording.hasRecording(filename);

        if (has && time > recording.recordingTimestamp(filename))
        {
            recording.updateRecordingTimestamp(filename, time);

            return true;
        }

        if (!has)
        {
            recording.addRecording(filename, time);
        }

        return !has;
    }

    public static void sendRecordTo(String filename, ServerPlayer player)
    {
        sendRecordTo(filename, player, -1);
    }

    public static void sendRecordTo(String filename, ServerPlayer player, int callbackID)
    {
        if (!playerNeedsAction(filename, player))
        {
            PacketFramesLoad packet = callbackID == -1 ? new PacketFramesLoad(filename, PacketFramesLoad.State.NOCHANGES) :
                                      new PacketFramesLoad(filename, PacketFramesLoad.State.NOCHANGES, callbackID);

            Dispatcher.sendTo(packet, player);

            return;
        }

        RecordManager manager = CommonProxy.manager;
        Record record = manager.records.get(filename);

        if (record == null)
        {
            try
            {
                record = new Record(filename);
                record.load(replayFile(filename));

                manager.records.put(filename, record);
            }
            catch (FileNotFoundException e)
            {
                Blockbuster.l10n.error(player, "recording.not_found", filename);
                record = null;
            }
            catch (Exception e)
            {
                Blockbuster.l10n.error(player, "recording.read", filename);
                e.printStackTrace();
                record = null;
            }
        }

        if (record != null)
        {
            record.resetUnload();

            PacketFramesLoad packet = callbackID == -1 ? new PacketFramesLoad(filename, record.preDelay, record.postDelay, record.frames) :
                                      new PacketFramesLoad(filename, record.preDelay, record.postDelay, record.frames, callbackID);

            Dispatcher.sendTo(packet, player);
        }
        else
        {
            PacketFramesLoad packet = callbackID == -1 ? new PacketFramesLoad(filename, PacketFramesLoad.State.ERROR) :
                                      new PacketFramesLoad(filename, PacketFramesLoad.State.ERROR, callbackID);

            Dispatcher.sendTo(packet, player);
        }
    }

    public static void sendRequestedRecord(int id, String filename, ServerPlayer player)
    {
        Record record = CommonProxy.manager.records.get(filename);

        if (playerNeedsAction(filename, player) && record != null)
        {
            record.resetUnload();

            Dispatcher.sendTo(new PacketRequestedFrames(id, record.filename, record.preDelay, record.postDelay, record.frames), player);
        }
        else if (record == null)
        {
            Blockbuster.l10n.error(player, "recording.not_found", filename);
        }
    }

    public static void unloadRecord(Record record)
    {
        String filename = record.filename;

        for (ServerPlayer player : getServerPlayers())
        {
            IRecording recording = Recording.get(player);

            if (recording != null && recording.hasRecording(filename))
            {
                recording.removeRecording(filename);

                Dispatcher.sendTo(new PacketUnloadFrames(filename), player);
            }
        }
    }

    /* records are saved on the server side */

    public static boolean saveRecord(Record record) throws IOException
    {
        return saveRecord(record, true);
    }

    public static boolean saveRecord(Record record, boolean unload) throws IOException
    {
        return saveRecord(record, true, unload);
    }

    public static boolean saveRecord(Record record, boolean savePast, boolean unload) throws IOException
    {
        record.dirty = false;

        boolean saved = record.save(replayFile(record.filename), savePast);

        if (unload)
        {
            unloadRecord(record);
        }

        return saved;
    }

    public static void dirtyRecord(Record record)
    {
        record.dirty = true;

        unloadRecord(record);
    }

    public static List<Frame> discontinuityEulerFilter(List<Frame> frames, int from, int to, Frame.RotationChannel channel)
    {
        List<Frame> filteredFrames = new ArrayList<>();

        if (to - from + 1 < 2) return filteredFrames;

        for (int i = from; i < frames.size() && i <= to; i++)
        {
            if (i == 0)
            {
                filteredFrames.add(frames.get(i));

                continue;
            }

            Frame filteredFrame = frames.get(i).copy();
            Frame prevFrame = frames.get(i - 1);

            if (i > from)
            {
                prevFrame = filteredFrames.get(i - from - 1);
            }

            switch (channel)
            {
                case BODY_YAW:
                    float prev = (float) Math.toRadians(prevFrame.bodyYaw);
                    float current = (float) Math.toRadians(frames.get(i).bodyYaw);
                    filteredFrame.bodyYaw = (float) Math.toDegrees(MathUtils.filterFlips(prev, current));

                    break;
                case HEAD_PITCH:
                    prev = (float) Math.toRadians(prevFrame.pitch);
                    current = (float) Math.toRadians(frames.get(i).pitch);
                    filteredFrame.pitch = (float) Math.toDegrees(MathUtils.filterFlips(prev, current));

                    break;
                case HEAD_YAW:
                    /* filter both yawHead and yaw... I hope that is correct, Minecraft is weird */
                    prev = (float) Math.toRadians(prevFrame.yawHead);
                    current = (float) Math.toRadians(frames.get(i).yawHead);
                    filteredFrame.yawHead = (float) Math.toDegrees(MathUtils.filterFlips(prev, current));

                    prev = (float) Math.toRadians(prevFrame.yaw);
                    current = (float) Math.toRadians(frames.get(i).yaw);
                    filteredFrame.yaw = (float) Math.toDegrees(MathUtils.filterFlips(prev, current));

                    break;
            }

            filteredFrames.add(filteredFrame);
        }

        return filteredFrames;
    }

    public static void applyFrameOnEntity(LivingEntity entity, Record record, int tick)
    {
        if (record == null || record.frames.isEmpty())
        {
            return;
        }

        tick = MathUtils.clamp(tick, 0, record.frames.size() - 1);

        Frame frame = record.frames.get(tick);

        frame.apply(entity, true);

        /* Frame does not apply bodyYaw, EntityActor.updateDistance() does... TODO refactor this*/
        entity.yBodyRot = frame.bodyYaw;

        syncFrameApply(frame, entity.getId(), entity.level().isClientSide);
    }

    public static void syncFrameApply(Frame frame, int entityID, boolean remote)
    {
        PacketApplyFrame packet = new PacketApplyFrame(frame, entityID);

        if (remote)
        {
            /* send to server which will also sync it with all other players */
            Dispatcher.sendToServer(packet);
        }
        else
        {
            /* already on server - sync with all players */
            for (ServerPlayer player : getServerPlayers())
            {
                Dispatcher.sendTo(packet, player);
            }
        }
    }
}
