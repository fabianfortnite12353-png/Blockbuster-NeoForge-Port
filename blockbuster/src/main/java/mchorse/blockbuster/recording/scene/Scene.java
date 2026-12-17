package mchorse.blockbuster.recording.scene;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jetbrains.annotations.Nullable;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.audio.AudioHandler;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.recording.scene.fake.FakePlayerFactory;
import mchorse.mclib.network.ForgeByteBufUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;

public class Scene
{
    public static long lastUpdate;

    /**
     * Pattern for finding numbered suffix
     */
    public static final Pattern NUMBERED_SUFFIX = Pattern.compile("_(\\d+)$");

    /**
     * Pattern for finding prefix
     */
    public static final Pattern PREFIX = Pattern.compile("^(.+)_([^_]+)$");

    /**
     * Pattern for finding indexes
     */
    public static final Pattern INDEXES = Pattern.compile("[^_]+");

    private String id = "";

    /**
     * List of replays
     */
    public List<Replay> replays = new ArrayList<Replay>();

    /**
     * Display title, used for client organization purposes
     */
    public String title = "";

    /**
     * Command which should be executed when scene starts playing
     */
    public String startCommand = "";

    /**
     * Command which should be executed when scene stops playing
     */
    public String stopCommand = "";

    /**
     * Whether scene's playback is looping
     */
    public boolean loops;

    private AudioHandler audioHandler = new AudioHandler();

    /* Runtime properties */

    /**
     * Whether this scene is active
     */
    public boolean playing;

    /**
     * Map of currently playing actors
     */
    public Map<Replay, RecordPlayer> actors = new HashMap<Replay, RecordPlayer>();

    public int actorsCount = 0;

    /**
     * Scene command sender
     */
    private SceneSender sender;

    /**
     * This tick used for checking if actors still playing
     */
    private int tick = 0;

    /**
     * Whether this scene gets recorded
     */
    private boolean wasRecording;

    /**
     * Whether it's paused
     */
    private boolean paused;

    /**
     * World instance
     */
    private Level world;

    private List<PlayerState> targetPlayers = new ArrayList<>();

    public boolean isPlayerTargetPlayback(Player player)
    {
        for (PlayerState state : this.targetPlayers)
        {
            if (state.getPlayer() == player)
            {
                return true;
            }
        }

        return false;
    }

    public List<Player> getTargetPlaybackPlayers()
    {
        List<Player> players = new ArrayList<>();

        for (PlayerState state : this.targetPlayers)
        {
            players.add(state.getPlayer());
        }

        return players;
    }

    public String getAudio()
    {
        return this.audioHandler.getAudioName();
    }

    public void setAudio(String audio)
    {
        this.audioHandler.setAudioName(audio);
    }

    public int getAudioShift()
    {
        return this.audioHandler.getAudioShift();
    }

    public void setAudioShift(int audioShift)
    {
        this.audioHandler.setAudioShift(audioShift);

        if (this.world != null && !this.world.isClientSide)
        {
            this.audioHandler.goTo(this.tick);
        }
    }

    public AudioHandler getAudioHandler()
    {
        return this.audioHandler;
    }

    public void syncAudio(ServerPlayer player)
    {
        this.audioHandler.syncPlayer(player);
    }

    public String getId()
    {
        return this.id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public void setWorld(Level world)
    {
        this.world = world;
    }

    public Level getWorld()
    {
        return this.world;
    }

    public int getTick()
    {
        return this.tick;
    }

    public int getCurrentTick()
    {
        for (RecordPlayer player : this.actors.values())
        {
            if (!player.isFinished() && !player.actor.isRemoved())
            {
                return player.tick;
            }
        }

        return 0;
    }

    /**
     * Set scene command sender
     */
    public void setSender(SceneSender sender)
    {
        this.sender = sender;
    }

    /**
     * Get a replay by its record filename.
     */
    public Replay getByFile(String filename)
    {
        for (Replay replay : this.replays)
        {
            if (replay.id.equals(filename))
            {
                return replay;
            }
        }

        return null;
    }

    /**
     * Get maximum length of this scene (the longest replay record).
     */
    public int getMaxLength()
    {
        int max = 0;

        for (Replay replay : this.replays)
        {
            Record record = null;

            try
            {
                record = CommonProxy.manager.get(replay.id);
            }
            catch (Exception e)
            {}

            if (record != null)
            {
                max = Math.max(max, record.getFullLength());
            }
        }

        return max;
    }

    public void tick()
    {
        if (Blockbuster.debugPlaybackTicks.get())
        {
            this.logTicks();
        }

        for (RecordPlayer player : this.actors.values())
        {
            if (!player.realPlayer && player.actor instanceof ServerPlayer)
            {
                ((ServerPlayer) player.actor).doTick();
            }
            else if (!player.actorUpdated)
            {
                player.next();
            }

            player.actorUpdated = false;
        }

        if (this.playing && !this.paused)
        {
            if (this.tick % 4 == 0 && !this.checkActors()) return;

            this.audioHandler.update();
            this.tick++;
        }
    }

    public void worldTick(Level world)
    {
        for (RecordPlayer player : this.actors.values())
        {
            if (player.actor.level() == world)
            {
                if (this.playing)
                {
                    player.checkAndSpawn();
                }

                player.playActions();
            }
        }
    }

    /**
     * Check whether collected actors are still playing
     */
    public boolean areActorsFinished()
    {
        int count = 0;

        for (Map.Entry<Replay, RecordPlayer> entry : this.actors.entrySet())
        {
            Replay replay = entry.getKey();
            RecordPlayer actor = entry.getValue();

            if (this.loops && actor.isFinished())
            {
                actor.record.reset(actor.actor);

                actor.startPlaying(replay.id, actor.kill);
                actor.record.applyAction(0, actor.actor);

                CommonProxy.manager.players.put(actor.actor, actor);
            }

            if ((actor.isFinished() && actor.playing) || actor.actor.isRemoved())
            {
                count++;
            }
        }

        return count == this.actorsCount;
    }

    /* Playback and editing */

    public boolean checkActors()
    {
        if (this.areActorsFinished() && !this.loops && !this.wasRecording)
        {
            this.stopPlayback(false);

            return false;
        }

        return true;
    }

    /**
     * Play the scene from the given tick.
     */
    public void startPlayback(int tick)
    {
        if (this.getWorld().isClientSide || this.playing || this.replays.isEmpty())
        {
            return;
        }

        for (Replay replay : this.replays)
        {
            if (replay.id.isEmpty())
            {
                RecordUtils.broadcastError("director.empty_filename");

                return;
            }
        }

        this.collectActors(null);

        LivingEntity firstActor = null;

        for (Map.Entry<Replay, RecordPlayer> entry : this.actors.entrySet())
        {
            Replay replay = entry.getKey();
            RecordPlayer actor = entry.getValue();

            if (firstActor == null)
            {
                firstActor = actor.actor;
            }

            actor.startPlaying(replay.id, tick, !this.loops);
        }

        this.playing = true;
        this.sendCommand(this.startCommand);

        if (firstActor != null)
        {
            CommonProxy.damage.addDamageControl(this, firstActor);
        }

        this.audioHandler.startAudio(tick);

        this.wasRecording = false;
        this.paused = false;
        this.tick = tick;
    }

    public void startPlayback(String exception, int tick)
    {
        if (this.getWorld().isClientSide || this.playing)
        {
            return;
        }

        this.collectActors(this.getByFile(exception));

        for (Map.Entry<Replay, RecordPlayer> entry : this.actors.entrySet())
        {
            Replay replay = entry.getKey();
            RecordPlayer actor = entry.getValue();

            actor.startPlaying(replay.id, tick, true);
        }

        this.playing = true;
        this.sendCommand(this.startCommand);

        this.audioHandler.startAudio(tick);

        this.wasRecording = true;
        this.paused = false;
        this.tick = tick;
    }

    public boolean spawn(int tick)
    {
        if (this.replays.isEmpty())
        {
            return false;
        }

        if (!this.actors.isEmpty())
        {
            this.stopPlayback(true);
        }

        for (Replay replay : this.replays)
        {
            if (replay.id.isEmpty())
            {
                RecordUtils.broadcastError("director.empty_filename");

                return false;
            }
        }

        this.collectActors(null);
        this.playing = true;
        this.paused = true;

        int j = 0;

        for (Map.Entry<Replay, RecordPlayer> entry : this.actors.entrySet())
        {
            Replay replay = entry.getKey();
            RecordPlayer actor = entry.getValue();

            if (j == 0 && actor.actor != null)
            {
                CommonProxy.damage.addDamageControl(this, actor.actor);
            }

            actor.playing = false;
            actor.startPlaying(replay.id, tick, true);
            actor.sync = true;
            actor.pause();

            for (int i = 0; i <= tick; i++)
            {
                actor.record.applyAction(i - actor.record.preDelay, actor.actor);
            }

            this.applySpawnMorph(actor, replay, tick);

            j++;
        }

        this.audioHandler.pauseAudio(tick);
        this.tick = tick;

        return true;
    }

    void applySpawnMorph(RecordPlayer actor, Replay replay, int tick)
    {
        actor.record.applyPreviousMorph(actor.actor, replay, tick, Record.MorphType.PAUSE);
    }

    public void stopPlayback(boolean triggered)
    {
        if (!triggered && !this.wasRecording || triggered)
        {
            this.wasRecording = false;
        }

        if (this.getWorld().isClientSide || !this.playing)
        {
            return;
        }

        this.tick = 0;

        for (Map.Entry<Replay, RecordPlayer> entry : this.actors.entrySet())
        {
            RecordPlayer actor = entry.getValue();

            actor.kill = true;
            actor.stopPlaying();
        }

        CommonProxy.damage.restoreDamageControl(this, this.getWorld());

        this.targetPlayers.forEach((playerState) ->
        {
            playerState.resetPlayerState();
        });

        this.targetPlayers.clear();

        this.audioHandler.stopAudio();

        this.actors.clear();
        this.playing = false;
        this.sendCommand(this.stopCommand);
    }

    /**
     * Toggle scene's playback
     */
    public boolean togglePlayback()
    {
        if (this.playing)
        {
            this.stopPlayback(true);
        }
        else
        {
            this.startPlayback(0);
        }

        return this.playing;
    }

    private void collectActors(Replay exception)
    {
        this.actors.clear();
        this.actorsCount = 0;

        for (Replay replay : this.replays)
        {
            if (replay == exception || !replay.enabled)
            {
                continue;
            }

            Level world = this.getWorld();
            LivingEntity actor = null;
            boolean real = false;

            /* Locate the target player (first-person playback). */
            if (!replay.target.isEmpty())
            {
                ServerPlayer player = this.getTargetPlayer(replay.target);

                if (player != null)
                {
                    if (!this.isPlayerTargetPlayback(player))
                    {
                        this.targetPlayers.add(new PlayerState(player));
                    }

                    actor = player;
                    real = true;
                }
            }

            if (actor == null && replay.fake && world instanceof ServerLevel)
            {
                actor = FakePlayerFactory.create((ServerLevel) world, replay, this.actorsCount);
            }

            if (actor == null)
            {
                EntityActor entity = new EntityActor(world);

                entity.wasAttached = true;
                actor = entity;
            }

            RecordPlayer player = CommonProxy.manager.play(replay.id, actor, Mode.BOTH, 0, true);

            if (real)
            {
                player.realPlayer();
            }

            if (player != null)
            {
                player.setReplay(replay);

                this.actorsCount++;
                replay.apply(actor);
                this.actors.put(replay, player);
            }
        }

        if (Blockbuster.modelBlockResetOnPlayback.get())
        {
            lastUpdate = System.currentTimeMillis();
        }
    }

    public enum TargetKind
    {
        RANDOM,
        TEAM,
        USERNAME
    }

    public static TargetKind classifyTarget(String target)
    {
        if (target == null)
        {
            return TargetKind.USERNAME;
        }

        if (target.equals("@r"))
        {
            return TargetKind.RANDOM;
        }

        if (target.startsWith("@"))
        {
            return TargetKind.TEAM;
        }

        return TargetKind.USERNAME;
    }

    private ServerPlayer getTargetPlayer(String target)
    {
        Level world = this.getWorld();

        if (target == null || world == null || world.getServer() == null)
        {
            return null;
        }

        PlayerList list = world.getServer().getPlayerList();
        TargetKind kind = classifyTarget(target);

        if (kind == TargetKind.RANDOM)
        {
            /* Pick a random player */
            List<ServerPlayer> players = list.getPlayers();

            if (players.isEmpty())
            {
                return null;
            }

            return players.get((int) (players.size() * Math.random()));
        }
        else if (kind == TargetKind.TEAM)
        {
            /* Pick the first player from the given team */
            PlayerTeam team = world.getScoreboard().getPlayerTeam(target.substring(1));

            if (team != null && !team.getPlayers().isEmpty())
            {
                return list.getPlayerByName(team.getPlayers().iterator().next());
            }
        }

        /* Get the player by username */
        return list.getPlayerByName(target);
    }

    public boolean isPlaying()
    {
        for (RecordPlayer player : this.actors.values())
        {
            if (player.playing)
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Pause the scene's playback (basically, pause all actors).
     */
    public void pause()
    {
        for (RecordPlayer actor : this.actors.values())
        {
            actor.pause();
        }

        this.audioHandler.pauseAudio();
        this.paused = true;
    }

    public void resume(int tick)
    {
        if (tick >= 0)
        {
            this.tick = tick;
        }

        for (RecordPlayer player : this.actors.values())
        {
            player.resume(tick);
        }

        this.audioHandler.resume(this.tick);
        this.paused = false;
    }

    /**
     * Make actors go to the given tick.
     */
    public void goTo(int tick, boolean actions)
    {
        this.tick = tick;

        for (Map.Entry<Replay, RecordPlayer> entry : this.actors.entrySet())
        {
            Replay replay = entry.getKey();

            if (tick == 0)
            {
                replay.apply(entry.getValue().actor);
            }

            entry.getValue().goTo(tick, actions);
        }

        this.audioHandler.goTo(tick);
    }

    /**
     * Reload actors.
     */
    public void reload(int tick)
    {
        this.stopPlayback(true);
        this.spawn(tick);
    }

    public boolean dupe(int index)
    {
        if (index < 0 || index >= this.replays.size())
        {
            return false;
        }

        Replay replay = this.replays.get(index).copy();

        replay.id = this.getNextSuffix(replay.id);
        this.replays.add(replay);

        return true;
    }

    public String getNextBaseSuffix(String filename)
    {
        if (filename.isEmpty())
        {
            return filename;
        }

        return this.getNextSuffix(filename + "_0");
    }

    public String getNextSuffix(String filename)
    {
        if (filename.isEmpty())
        {
            return filename;
        }

        Matcher matcher = NUMBERED_SUFFIX.matcher(filename);

        String prefix = filename;
        boolean found = matcher.find();
        int max = 0;

        if (found)
        {
            prefix = filename.substring(0, matcher.start());
        }

        for (Replay other : this.replays)
        {
            if (other.id.startsWith(prefix))
            {
                matcher = NUMBERED_SUFFIX.matcher(other.id);

                if (matcher.find() && other.id.substring(0, matcher.start()).equals(prefix))
                {
                    max = Math.max(max, Integer.parseInt(matcher.group(1)));
                }
            }
        }

        return prefix + "_" + (max + 1);
    }

    public void setupIds()
    {
        for (Replay replay : this.replays)
        {
            if (replay.id.isEmpty())
            {
                replay.id = this.getNextBaseSuffix(this.getId());
            }
        }
    }

    public void renamePrefix(String newPrefix)
    {
        this.renamePrefix(null, newPrefix, null);
    }

    public void renamePrefix(@Nullable String oldPrefix, String newPrefix, Function<String, String> process)
    {
        //default format <scene name>_<id>
        for (Replay replay : this.replays)
        {
            Matcher matcher = PREFIX.matcher(replay.id);

            /* test whether <scene name> is at the beginning
            *  and whether there are multiple indexes*/
            if (oldPrefix != null && replay.id.startsWith(oldPrefix + "_"))
            {
                String indexes = replay.id.substring(oldPrefix.length() + 1); //length+1 to exclude "_"
                Matcher matcherIndexes = INDEXES.matcher(indexes);

                int counter = 0;

                while (matcherIndexes.find())
                {
                    counter++;
                }

                /* there are multiple indexes separated by _ */
                if (counter > 1)
                {
                    replay.id = newPrefix + "_" + indexes;

                    continue;
                }
            }

            if (matcher.find())
            {
                replay.id = newPrefix + "_" + matcher.group(2);
            }
            else if (process != null)
            {
                replay.id = process.apply(replay.id);
            }
        }
    }

    /**
     * Send a command through the scene sender (permission-free, silent).
     */
    public void sendCommand(String command)
    {
        if (this.sender != null && !command.isEmpty())
        {
            CommandSourceStack source = this.sender.create();
            Level world = this.getWorld();

            if (source != null && world != null && world.getServer() != null)
            {
                world.getServer().getCommands().performPrefixedCommand(source, command);
            }
        }
    }

    /**
     * Log first actor's ticks (for debug purposes).
     */
    public void logTicks()
    {
        if (this.actors.isEmpty())
        {
            return;
        }

        RecordPlayer actor = this.actors.values().iterator().next();

        if (actor != null)
        {
            Blockbuster.LOGGER.info("Scene tick: " + actor.getTick());
        }
    }

    public void copy(Scene scene)
    {
        /* There is no need to copy itself, copying itself will lead to
         * lost of replay data as it clears its replays and then will have
         * nothing to copy over... */
        if (this == scene)
        {
            return;
        }

        this.replays.clear();

        scene.replays.forEach((element) ->
        {
            this.replays.add(element.copy());
        });

        this.loops = scene.loops;
        this.title = scene.title;
        this.startCommand = scene.startCommand;
        this.stopCommand = scene.stopCommand;

        this.audioHandler.copy(scene.audioHandler);
    }

    /* NBT methods */

    public void fromNBT(CompoundTag compound)
    {
        this.replays.clear();

        ListTag tagList = compound.getList("Actors", Tag.TAG_COMPOUND);

        for (int i = 0; i < tagList.size(); i++)
        {
            Replay replay = new Replay();

            replay.fromNBT(tagList.getCompound(i));
            this.replays.add(replay);
        }

        this.loops = compound.getBoolean("Loops");
        this.title = compound.getString("Title");
        this.startCommand = compound.getString("StartCommand");
        this.stopCommand = compound.getString("StopCommand");

        this.audioHandler.fromNBT(compound);
    }

    public void toNBT(CompoundTag compound)
    {
        ListTag tagList = new ListTag();

        for (int i = 0; i < this.replays.size(); i++)
        {
            CompoundTag tag = new CompoundTag();

            this.replays.get(i).toNBT(tag);
            tagList.add(tag);
        }

        compound.put("Actors", tagList);
        compound.putBoolean("Loops", this.loops);
        compound.putString("Title", this.title);
        compound.putString("StartCommand", this.startCommand);
        compound.putString("StopCommand", this.stopCommand);

        this.audioHandler.toNBT(compound);
    }

    /* ByteBuf methods */

    public void fromBuf(ByteBuf buffer)
    {
        this.id = ForgeByteBufUtils.readUTF8String(buffer);
        this.replays.clear();

        for (int i = 0, c = buffer.readInt(); i < c; i++)
        {
            Replay replay = new Replay();

            this.replays.add(replay);
            replay.fromBuf(buffer);
        }

        this.loops = buffer.readBoolean();
        this.title = ForgeByteBufUtils.readUTF8String(buffer);
        this.startCommand = ForgeByteBufUtils.readUTF8String(buffer);
        this.stopCommand = ForgeByteBufUtils.readUTF8String(buffer);

        this.audioHandler.fromBytes(buffer);
    }

    public void toBuf(ByteBuf buffer)
    {
        ForgeByteBufUtils.writeUTF8String(buffer, this.id);
        buffer.writeInt(this.replays.size());

        for (Replay replay : this.replays)
        {
            replay.toBuf(buffer);
        }

        buffer.writeBoolean(this.loops);
        ForgeByteBufUtils.writeUTF8String(buffer, this.title);
        ForgeByteBufUtils.writeUTF8String(buffer, this.startCommand);
        ForgeByteBufUtils.writeUTF8String(buffer, this.stopCommand);

        this.audioHandler.toBytes(buffer);
    }

    public class PlayerState
    {
        private Player player;
        private NonNullList<ItemStack> mainInventory;
        private int experienceLevel;
        private int experienceTotal;
        /** The current amount of experience within the player's experience bar. */
        private float experience;
        private int foodLevel;

        public PlayerState(Player player)
        {
            this.player = player;

            /* data structure used for the main inventory list (36 slots) */
            this.mainInventory = NonNullList.withSize(36, ItemStack.EMPTY);

            for (int i = 0; i < this.mainInventory.size(); i++)
            {
                this.mainInventory.set(i, player.getInventory().items.get(i).copy());
            }

            this.experience = player.experienceProgress;
            this.experienceLevel = player.experienceLevel;
            this.experienceTotal = player.totalExperience;
            this.foodLevel = player.getFoodData().getFoodLevel();
        }

        public Player getPlayer()
        {
            return this.player;
        }

        /**
         * Resets the player's attributes stored by this state.
         */
        public void resetPlayerState()
        {
            for (int i = 0; i < this.player.getInventory().items.size(); i++)
            {
                this.player.getInventory().items.set(i, this.mainInventory.get(i).copy());
            }

            this.player.experienceProgress = this.experience;
            this.player.experienceLevel = this.experienceLevel;
            this.player.totalExperience = this.experienceTotal;
            this.player.getFoodData().setFoodLevel(this.foodLevel);
        }
    }
}
