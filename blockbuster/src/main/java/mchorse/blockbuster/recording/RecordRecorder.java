package mchorse.blockbuster.recording;

import java.util.ArrayList;
import java.util.List;

import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.capturing.PlayerTracker;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.recording.data.Record;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class RecordRecorder
{
    /**
     * Initial record
     */
    public Record record;

    public List<Action> actions = new ArrayList<Action>();

    /**
     * Recording mode (record actions, frames or both)
     */
    public Mode mode;

    /**
     * Current recording tick
     */
    public int tick = 0;

    /**
     * Recording offset
     */
    public int offset = 0;

    /**
     * Whether recorded player should be teleported back
     */
    public boolean teleportBack;

    /**
     * First frame (to restore the position)
     */
    private Frame first;

    /**
     * The offset of yaw between before and after {@link Mth#wrapDegrees(float)}
     */
    private float yawOffset;

    public PlayerTracker tracker;

    public RecordRecorder(Record record, Mode mode, Player player, boolean teleportBack)
    {
        this(record, mode, capture(player), teleportBack);
    }

    public RecordRecorder(Record record, Mode mode, Frame first, boolean teleportBack)
    {
        this.record = record;
        this.mode = mode;
        this.teleportBack = teleportBack;
        this.first = first;

        this.yawOffset = this.first.yaw - Mth.wrapDegrees(this.first.yaw);

        if (mode == Mode.ACTIONS || mode == Mode.BOTH)
        {
            this.tracker = new PlayerTracker(this);
        }
    }

    private static Frame capture(Player player)
    {
        Frame frame = new Frame();

        frame.fromPlayer(player);

        return frame;
    }

    /**
     * Record frame from the player
     */
    public void record(Player player)
    {
        boolean both = this.mode == Mode.BOTH;
        Frame frame = null;

        if (this.mode == Mode.FRAMES || both)
        {
            frame = capture(player);
        }

        if (this.mode == Mode.ACTIONS || both)
        {
            this.tracker.track(player);
        }

        this.record(frame);
    }

    void record(Frame frame)
    {
        boolean both = this.mode == Mode.BOTH;

        if (this.mode == Mode.FRAMES || both)
        {
            frame.yaw -= this.yawOffset;
            frame.yawHead -= this.yawOffset;
            frame.bodyYaw -= this.yawOffset;
            frame.mountYaw -= this.yawOffset;

            this.record.frames.add(frame);
        }

        if (this.mode == Mode.ACTIONS || both)
        {
            List<Action> list = null;

            if (!this.actions.isEmpty())
            {
                list = new ArrayList<Action>();
                list.addAll(this.actions);

                this.actions.clear();
            }

            this.record.actions.add(list);
        }

        this.tick++;
    }

    public void stop(Player player)
    {
        if (this.teleportBack && player instanceof ServerPlayer)
        {
            ((ServerPlayer) player).connection.teleport(this.first.x, this.first.y, this.first.z, this.first.yaw, this.first.pitch);
        }
    }

    public void applyOld(Record oldRecord)
    {
        this.record.frames.addAll(oldRecord.frames);

        if (this.offset > 0)
        {
            List<List<Action>> actions = this.record.actions;
            int newSize = this.offset + actions.size();

            this.record.actions = oldRecord.actions;

            if (this.record.actions.size() < newSize)
            {
                while (this.record.actions.size() < newSize)
                {
                    this.record.actions.add(null);
                }
            }

            for (int i = 0; i < actions.size(); i++)
            {
                this.record.addActions(this.offset + i, actions.get(i));
            }
        }
    }
}
