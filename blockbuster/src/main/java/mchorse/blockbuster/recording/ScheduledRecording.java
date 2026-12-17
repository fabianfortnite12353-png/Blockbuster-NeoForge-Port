package mchorse.blockbuster.recording;

import net.minecraft.server.level.ServerPlayer;

public class ScheduledRecording
{
    public RecordRecorder recorder;
    public ServerPlayer player;
    public Runnable runnable;
    public int countdown;
    public int offset;

    public ScheduledRecording(RecordRecorder recorder, ServerPlayer player, Runnable runnable, int countdown, int offset)
    {
        this.recorder = recorder;
        this.player = player;
        this.runnable = runnable;
        this.countdown = countdown;
        this.offset = offset;
    }

    public void run()
    {
        if (this.runnable != null)
        {
            this.runnable.run();
        }
    }
}
