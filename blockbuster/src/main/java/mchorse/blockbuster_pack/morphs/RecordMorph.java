package mchorse.blockbuster_pack.morphs;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.recording.actions.PacketRequestAction;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.recording.scene.Replay;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.utils.Animation;
import mchorse.metamorph.api.morphs.utils.ISyncableMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;

public class RecordMorph extends AbstractMorph implements ISyncableMorph
{
    public static Function<String, Record> recordSource;

    public static Consumer<String> recordRequester;

    public EntityActor actor;

    public boolean reload;

    /**
     * Initial morph, rendered before playback has begun and re-applied on loop.
     */
    public AbstractMorph initial;

    /**
     * Record which should be played on this morph
     */
    public String record = "";

    /**
     * Loop the actor
     */
    public boolean loop = true;

    public int randomSkip;

    private boolean initiate;
    private Animation animation = new Animation();
    private Replay replay = new Replay();

    public RecordMorph()
    {
        super();

        this.name = "blockbuster.record";
    }

    public void setRecord(String record)
    {
        this.record = record;
        this.reload = true;
    }

    public static double renderOffset(double prevPos, double pos, float partialTicks, double first)
    {
        return (prevPos + (pos - prevPos) * partialTicks) - first;
    }

    @Override
    public void pause(AbstractMorph previous, int offset)
    {
        this.animation.pause(offset);
    }

    @Override
    public boolean isPaused()
    {
        return this.animation.paused;
    }

    @Override
    public void resume()
    {
        this.animation.paused = false;
    }

    void previewActor(Record record)
    {
        int length = record.getLength();

        if (length <= 0)
        {
            warnEmptyRecord(record.filename);

            return;
        }

        int tick = this.animation.progress % length;

        Frame frame = record.getFrame(Math.max(tick - 1, 0));

        if (frame == null)
        {
            return;
        }

        frame.apply(this.actor, true);

        if (frame.hasBodyYaw)
        {
            this.actor.yBodyRotO = this.actor.yBodyRot = frame.bodyYaw;
        }

        this.actor.xo = this.actor.getX();
        this.actor.yo = this.actor.getY();
        this.actor.zo = this.actor.getZ();

        this.actor.yRotO = this.actor.getYRot();
        this.actor.xRotO = this.actor.getXRot();
        this.actor.yHeadRotO = this.actor.getYHeadRot();
        this.actor.yBodyRotO = this.actor.yBodyRot;
        this.actor.playback.tick = tick;
        this.actor.playback.playing = false;

        if (!this.isPaused())
        {
            frame = record.getFrame(tick);

            if (frame == null)
            {
                return;
            }

            frame.apply(this.actor, true);

            if (frame.hasBodyYaw)
            {
                this.actor.yBodyRot = frame.bodyYaw;
            }
        }

        this.initiate = true;
    }

    @Override
    protected String getSubclassDisplayName()
    {
        return "Record";
    }

    public boolean isInitiated()
    {
        return this.initiate;
    }

    /** Client render body hook: mark the actor seeded (see {@link #isInitiated}). */
    public void setInitiated(boolean initiated)
    {
        this.initiate = initiated;
    }

    public AbstractMorph getActorMorph()
    {
        return this.actor == null ? null : this.actor.getMorph();
    }

    private void setActorMorph(AbstractMorph morph)
    {
        this.actor.morph.setDirect(morph);
    }

    public void initiateActor(Level world)
    {
        if (this.reload)
        {
            this.actor = null;
            this.initiate = false;
            this.reload = false;
        }

        if (this.actor == null)
        {
            this.actor = new EntityActor(world);
            this.setActorMorph(MorphUtils.copy(this.initial));
            this.actor.playback = new RecordPlayer(null, Mode.FRAMES, this.actor);
            this.actor.playback.tick = (int) (this.randomSkip * Math.random());
            this.actor.manual = true;

            Record record = getClientRecord(this.record);

            if (record == null && !this.record.isEmpty())
            {
                requestRecording(this.record);
            }
            else if (this.animation.progress != 0 && record != null)
            {
                if (record.actions.isEmpty())
                {
                    /* Just to prevent it from spamming messages */
                    record.actions.add(new ArrayList<Action>());
                    Dispatcher.sendToServer(new PacketRequestAction(this.record, false));
                }

                this.actor.playback.record = record;

                this.replay.morph = this.initial;
                this.previewActor(record);

                this.applyPreviousMorph(record, this.animation.progress, this.isPaused() ? Record.MorphType.PAUSE : Record.MorphType.FORCE);
            }
        }
    }

    @Override
    public void update(LivingEntity target)
    {
        super.update(target);

        if (target.level().isClientSide)
        {
            this.updateActor();
        }
    }

    void updateActor()
    {
        if (this.actor != null)
        {
            RecordPlayer player = this.actor.playback;

            if (player.record == null)
            {
                player.record = getClientRecord(this.record);

                if (player.record != null)
                {
                    this.previewActor(player.record);
                }

                if (player.record != null && player.record.actions.isEmpty())
                {
                    /* Just to prevent it from spamming messages */
                    player.record.actions.add(new ArrayList<Action>());
                    Dispatcher.sendToServer(new PacketRequestAction(this.record, false));
                }
            }
            else
            {
                if (this.isPaused() && this.actor.playback.record != null)
                {
                    this.previewActor(this.actor.playback.record);
                    this.applyPreviousMorph(this.actor.playback.record, this.animation.progress, Record.MorphType.PAUSE);
                }
                else
                {
                    if (this.animation.progress != 0)
                    {
                        this.actor.playback.playing = true;
                        this.actor.playback.tick = this.animation.progress + 1;

                        this.animation.progress = 0;
                    }

                    this.actor.tick();
                }

                if (!this.isPaused() && this.actor.playback.isFinished() && this.loop)
                {
                    this.actor.playback.record.reset(this.actor);
                    this.actor.playback.tick = (int) (this.randomSkip * Math.random());
                    this.actor.playback.record.applyAction(0, this.actor, true);
                    this.setActorMorph(MorphUtils.copy(this.initial));
                }
            }
        }
        else
        {
            this.animation.progress++;
        }
    }

    static Record getClientRecord(String record)
    {
        Record found = recordSource == null ? null : recordSource.apply(record);

        if (found != null && found.getLength() <= 0)
        {
            warnEmptyRecord(record);

            return null;
        }

        return found;
    }

    private static final Set<String> warnedEmpty = ConcurrentHashMap.newKeySet();

    private static final AtomicInteger emptyRecordWarnings = new AtomicInteger();

    private static void warnEmptyRecord(String record)
    {
        if (warnedEmpty.add(String.valueOf(record)))
        {
            emptyRecordWarnings.incrementAndGet();

            Blockbuster.LOGGER.warn(
                "Record morph: record '{}' has no frames and no actions - rendering the initial morph instead. "
                + "Recordings saved by a build an older version were written with an empty frame list; re-record it.",
                record);
        }
    }

    public static void resetEmptyRecordWarnings()
    {
        warnedEmpty.clear();
        emptyRecordWarnings.set(0);
    }

    public static int emptyRecordWarnings()
    {
        return emptyRecordWarnings.get();
    }

    private static void requestRecording(String record)
    {
        if (recordRequester != null)
        {
            recordRequester.accept(record);
        }
    }

    void applyPreviousMorph(Record record, int progress, Record.MorphType type)
    {
        record.applyPreviousMorph(this.actor, this.replay, progress, type);
    }

    @Override
    public AbstractMorph create()
    {
        return new RecordMorph();
    }

    @Override
    public boolean canMerge(AbstractMorph morph)
    {
        if (morph instanceof RecordMorph)
        {
            RecordMorph recmorph = (RecordMorph) morph;

            this.mergeBasic(morph);

            if (!recmorph.animation.ignored)
            {
                this.animation.merge(recmorph.animation);
            }

            if (!recmorph.record.equals(this.record))
            {
                this.copy(recmorph);
            }

            return true;
        }

        return super.canMerge(morph);
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof RecordMorph)
        {
            RecordMorph morph = (RecordMorph) from;

            this.record = morph.record;
            this.loop = morph.loop;
            this.randomSkip = morph.randomSkip;
            this.initial = MorphUtils.copy(morph.initial);
        }
    }

    @Override
    public float getWidth(LivingEntity target)
    {
        return 0.6F;
    }

    @Override
    public float getHeight(LivingEntity target)
    {
        return 1.8F;
    }

    @Override
    public boolean equals(Object obj)
    {
        boolean result = super.equals(obj);

        if (obj instanceof RecordMorph)
        {
            RecordMorph record = (RecordMorph) obj;

            result = result && Objects.equals(record.record, this.record);
            result = result && Objects.equals(record.initial, this.initial);
            result = result && record.loop == this.loop;
            result = result && record.randomSkip == this.randomSkip;
        }

        return result;
    }

    @Override
    public void reset()
    {
        super.reset();

        this.initial = null;
        this.record = "";
        this.reload = true;
        this.loop = true;
        this.randomSkip = 0;
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if (tag.contains("Initial", Tag.TAG_COMPOUND))
        {
            this.initial = MorphManager.INSTANCE.morphFromNBT(tag.getCompound("Initial"));
        }

        if (tag.contains("Record", Tag.TAG_STRING))
        {
            this.record = tag.getString("Record");
        }

        if (tag.contains("Loop"))
        {
            this.loop = tag.getBoolean("Loop");
        }

        if (tag.contains("RandomDelay"))
        {
            this.randomSkip = tag.getInt("RandomDelay");
        }
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (this.initial != null)
        {
            CompoundTag morph = new CompoundTag();

            this.initial.toNBT(morph);
            tag.put("Initial", morph);
        }

        if (!this.record.isEmpty())
        {
            tag.putString("Record", this.record);
        }

        if (!this.loop)
        {
            tag.putBoolean("Loop", this.loop);
        }

        if (this.randomSkip != 0)
        {
            tag.putInt("RandomDelay", this.randomSkip);
        }
    }
}
