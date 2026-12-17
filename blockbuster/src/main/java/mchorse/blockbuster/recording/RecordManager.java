package mchorse.blockbuster.recording;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketCaption;
import mchorse.blockbuster.network.common.recording.PacketPlayback;
import mchorse.blockbuster.network.common.recording.PacketPlayerRecording;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.DamageAction;
import mchorse.blockbuster.recording.data.FrameChunk;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.recording.scene.fake.FakePlayerLifecycle;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.metamorph.api.MorphAPI;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class RecordManager
{
    /**
     * Loaded records
     */
    public Map<String, Record> records = new HashMap<String, Record>();

    /**
     * Incomplete chunk frame only records (for recording big records)
     */
    public Map<String, FrameChunk> chunks = new HashMap<String, FrameChunk>();

    public Map<Player, RecordRecorder> recorders = new HashMap<Player, RecordRecorder>();

    public Map<LivingEntity, RecordPlayer> players = new HashMap<LivingEntity, RecordPlayer>();

    /**
     * Scheduled recordings
     */
    public Map<Player, ScheduledRecording> scheduled = new HashMap<Player, ScheduledRecording>();

    /**
     * Get action list for given player
     */
    public List<Action> getActions(Player player)
    {
        RecordRecorder recorder = this.recorders.get(player);

        return recorder == null ? null : recorder.actions;
    }

    public boolean record(String filename, Player player, Mode mode, boolean teleportBack, boolean notify, Runnable runnable)
    {
        return this.record(filename, player, mode, teleportBack, notify, 0, runnable);
    }

    /**
     * Start recording given player to record with given filename
     */
    public boolean record(String filename, Player player, Mode mode, boolean teleportBack, boolean notify, int offset, Runnable runnable)
    {
        Runnable proxy = () ->
        {
            if (offset > 0 && this.records.get(filename) != null && notify)
            {
                RecordPlayer recordPlayer = this.play(filename, player, Mode.ACTIONS, false);

                recordPlayer.tick = offset;
                EntityUtils.setRecordPlayer(player, recordPlayer.realPlayer());
            }

            if (runnable != null)
            {
                runnable.run();
            }
        };

        if (this.recorders.containsKey(player))
        {
            proxy.run();
        }

        if (filename.isEmpty() || this.halt(player, false, notify))
        {
            if (filename.isEmpty())
            {
                RecordUtils.broadcastError("recording.empty_filename");
            }

            return false;
        }

        for (RecordRecorder recorder : this.recorders.values())
        {
            if (recorder.record.filename.equals(filename))
            {
                RecordUtils.broadcastInfo("recording.recording", filename);

                return false;
            }
        }

        RecordRecorder recorder = new RecordRecorder(new Record(filename), mode, player, teleportBack);

        recorder.offset = offset;

        if (player.level().isClientSide)
        {
            this.recorders.put(player, recorder);
        }
        else
        {
            this.setupPlayerData(recorder, player);
            CommonProxy.damage.addDamageControl(recorder, player);

            this.scheduled.put(player, new ScheduledRecording(recorder, (ServerPlayer) player, proxy, (int) (Blockbuster.recordingCountdown.get() * 20), offset));
        }

        return true;
    }

    private void setupPlayerData(RecordRecorder recorder, Player player)
    {
        CompoundTag tag = new CompoundTag();

        player.addAdditionalSaveData(tag);
        recorder.record.playerData = tag;

        if (MPMHelper.isLoaded())
        {
            tag = MPMHelper.getMPMData(player);

            if (tag != null)
            {
                recorder.record.playerData.put("MPMData", tag);
            }
        }
    }

    /**
     * Stop recording given player
     */
    public boolean halt(Player player, boolean hasDied, boolean notify)
    {
        return this.halt(player, hasDied, notify, false);
    }

    /**
     * Stop recording given player
     */
    public boolean halt(Player player, boolean hasDied, boolean notify, boolean canceled)
    {
        /* Stop countdown */
        ScheduledRecording scheduled = this.scheduled.get(player);

        if (scheduled != null)
        {
            this.scheduled.remove(player);
            this.sendCaption(scheduled.player, null);

            return true;
        }

        /* Stop the recording via command or whatever the source is */
        RecordRecorder recorder = this.recorders.get(player);

        if (recorder != null)
        {
            Record record = recorder.record;
            String filename = record.filename;

            if (!canceled && hasDied && !record.actions.isEmpty())
            {
                record.addAction(record.actions.size() - 1, new DamageAction(200.0F));
            }
            else
            {
                recorder.stop(player);
            }

            /* Remove action preview for previously recorded actions */
            RecordPlayer recordPlayer = this.players.get(player);

            if (recordPlayer != null && recordPlayer.realPlayer)
            {
                this.players.remove(player);

                EntityUtils.setRecordPlayer(player, null);
            }

            if (!canceled)
            {
                /* Apply old player recording */
                try
                {
                    Record oldRecord = this.get(filename);

                    recorder.applyOld(oldRecord);
                }
                catch (Exception e)
                {}

                this.records.put(filename, record);
            }

            this.recorders.remove(player);
            MorphAPI.demorph(player);

            if (notify)
            {
                CommonProxy.damage.restoreDamageControl(recorder, player.level());

                if (player instanceof ServerPlayer serverPlayer)
                {
                    Dispatcher.sendTo(new PacketPlayerRecording(false, "", 0, canceled), serverPlayer);
                }
            }

            return true;
        }

        return false;
    }

    /**
     * Version with default tick parameter
     */
    public RecordPlayer play(String filename, LivingEntity actor, Mode mode, boolean kill)
    {
        return this.play(filename, actor, mode, 0, kill);
    }

    public RecordPlayer play(String filename, LivingEntity actor, Mode mode, int tick, boolean kill)
    {
        if (this.players.containsKey(actor))
        {
            return null;
        }

        try
        {
            Record record = this.get(filename);

            if (record.frames.size() == 0)
            {
                RecordUtils.broadcastError("recording.empty_record", filename);

                return null;
            }

            RecordPlayer playback = new RecordPlayer(record, mode, actor);

            playback.tick = tick;
            playback.kill = kill;
            playback.applyFrame(tick, actor, true);

            EntityUtils.setRecordPlayer(actor, playback);

            this.players.put(actor, playback);

            return playback;
        }
        catch (FileNotFoundException e)
        {
            RecordUtils.broadcastError("recording.not_recorded", filename);
        }
        catch (Exception e)
        {
            RecordUtils.broadcastError("recording.read", filename);
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Stop playback for the given record player
     */
    public void stop(RecordPlayer actor)
    {
        if (!this.players.containsKey(actor.actor))
        {
            return;
        }

        if (actor.actor.getHealth() > 0.0F)
        {
            if (actor.kill)
            {
                actor.actor.stopRiding();

                if (actor.realPlayer)
                {
                    if (actor.actor instanceof ServerPlayer serverPlayer)
                    {
                        Dispatcher.sendTo(new PacketPlayback(actor.actor.getId(), false, actor.realPlayer, ""), serverPlayer);
                    }
                }
                else
                {
                    actor.actor.discard();

                    if (FakePlayerLifecycle.shouldLogOut(actor.actor, actor.realPlayer, actor.kill))
                    {
                        FakePlayerLifecycle.logOut((ServerPlayer) actor.actor);
                    }
                }
            }
            else
            {
                Dispatcher.sendToTracked(actor.actor, new PacketPlayback(actor.actor.getId(), false, actor.realPlayer, ""));
            }
        }

        this.players.remove(actor.actor);
        EntityUtils.setRecordPlayer(actor.actor, null);
    }

    public boolean cancel(Player player)
    {
        return this.halt(player, false, true, true);
    }

    /**
     * Reset the tracking manager data
     */
    public void reset()
    {
        for (Record record : this.records.values())
        {
            if (record.dirty)
            {
                try
                {
                    record.save(RecordUtils.replayFile(record.filename));
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        }

        this.records.clear();
        this.chunks.clear();
        this.recorders.clear();
        this.players.clear();
    }

    /**
     * Abort the recording of action for given player
     */
    public void abort(Player player)
    {
        if (this.recorders.containsKey(player))
        {
            RecordRecorder recorder = this.recorders.remove(player);

            RecordUtils.broadcastError("recording.logout", recorder.record.filename);
        }
    }

    public Record get(String filename) throws Exception
    {
        Record record = this.records.get(filename);

        if (record == null)
        {
            File file = RecordUtils.replayFile(filename);

            record = new Record(filename);
            record.load(file);

            this.records.put(filename, record);
        }

        return record;
    }

    public Record getClient(String filename)
    {
        Record record = this.records.get(filename);

        if (record == null)
        {
            try (InputStream stream = RecordUtils.getLocalReplay(filename))
            {
                if (stream == null)
                {
                    return null;
                }

                CompoundTag tag = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());

                record = new Record(filename);
                record.load(tag);

                this.records.put(filename, record);
            }
            catch (Exception e)
            {}
        }

        return record;
    }

    /**
     * Unload old records and check scheduled actions
     */
    public void tick()
    {
        if (Blockbuster.recordUnload.get() && !this.records.isEmpty())
        {
            this.checkAndUnloadRecords();
        }

        if (!this.scheduled.isEmpty())
        {
            this.checkScheduled();
        }
    }

    private void checkAndUnloadRecords()
    {
        Iterator<Map.Entry<String, Record>> iterator = this.records.entrySet().iterator();

        while (iterator.hasNext())
        {
            Record record = iterator.next().getValue();

            record.unload--;

            if (record.unload <= 0)
            {
                iterator.remove();
                RecordUtils.unloadRecord(record);

                try
                {
                    if (record.dirty)
                    {
                        record.save(RecordUtils.replayFile(record.filename));
                        record.dirty = false;
                    }
                }
                catch (IOException e)
                {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Check for scheduled records and countdown them.
     */
    private void checkScheduled()
    {
        Iterator<ScheduledRecording> it = this.scheduled.values().iterator();

        while (it.hasNext())
        {
            ScheduledRecording record = it.next();

            if (record.countdown % 2 == 0)
            {
                this.sendCaption(record.player, Component.translatable("blockbuster.start_recording", record.recorder.record.filename, String.valueOf(record.countdown / 20F)));
            }

            if (record.countdown <= 0)
            {
                record.run();
                this.recorders.put(record.player, record.recorder);
                this.sendCaption(record.player, null);

                if (record.player != null)
                {
                    Dispatcher.sendTo(new PacketPlayerRecording(true, record.recorder.record.filename, record.offset, false), record.player);
                }

                it.remove();

                continue;
            }

            record.countdown--;
        }
    }

    private void sendCaption(ServerPlayer player, Component text)
    {
        if (player != null)
        {
            Dispatcher.sendTo(new PacketCaption(text), player);
        }
    }

    public void rename(String old, Record record)
    {
        RecordUtils.unloadRecord(record);

        this.records.remove(old);
        this.records.put(record.filename, record);

        for (String iter : RecordUtils.getReplayIterations(old))
        {
            File oldIter = new File(RecordUtils.replayFile(old).getAbsolutePath() + "~" + iter);

            oldIter.renameTo(new File(RecordUtils.replayFile(record.filename).getAbsolutePath() + "~" + iter));
        }

        RecordUtils.replayFile(old).delete();
    }
}
