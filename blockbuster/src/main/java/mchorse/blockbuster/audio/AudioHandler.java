package mchorse.blockbuster.audio;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.audio.PacketAudio;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.network.IByteBufSerializable;
import mchorse.mclib.network.INBTSerializable;
import mchorse.mclib.utils.ForgeUtils;
import mchorse.mclib.utils.ICopy;
import mchorse.mclib.utils.LatencyTimer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public class AudioHandler implements ICopy<AudioHandler>, INBTSerializable, IByteBufSerializable
{
    /**
     * Cache of the current audio state. This does not need to be serialized.
     */
    private AudioState audioState = AudioState.STOP;

    private final ValueInt audioShift = new ValueInt("audio_shift");
    private final ValueString audio = new ValueString("audio_name");

    private int tick;

    public String getAudioName()
    {
        return this.audio.get();
    }

    public void setAudioName(String audio)
    {
        this.audio.set((audio == null) ? "" : audio);
    }

    public int getAudioShift()
    {
        return this.audioShift.get();
    }

    public void setAudioShift(int audioShift)
    {
        this.audioShift.set(audioShift);
    }

    public AudioState getAudioState()
    {
        return this.audioState;
    }

    public boolean hasAudio()
    {
        return this.audio.get() != null && !this.audio.get().isEmpty();
    }

    public boolean isPlaying()
    {
        switch (this.audioState)
        {
            case REWIND:
            case RESUME_SET:
            case RESUME:
            case SET:
                return true;
            case PAUSE:
            case STOP:
            case PAUSE_SET:
                return false;
        }

        return false;
    }

    public void pauseAudio()
    {
        this.setAudioStateTick(AudioState.PAUSE, this.tick);
    }

    public void pauseAudio(int tick)
    {
        this.setAudioStateTick(AudioState.PAUSE_SET, tick);
    }

    public void resume(int tick)
    {
        this.setAudioStateTick(AudioState.RESUME_SET, tick);
    }

    /**
     * Stops the audio.
     */
    public void stopAudio()
    {
        this.audioState = AudioState.STOP;

        this.sendAudioState(AudioState.STOP, Blockbuster.audioSync.get());
    }

    public void goTo(int tick)
    {
        this.setAudioStateTick(this.isPlaying() ? AudioState.SET : AudioState.PAUSE_SET, tick);
    }

    /**
     * @param tick the global scene tick.
     */
    public void startAudio(int tick)
    {
        this.setAudioStateTick(AudioState.REWIND, tick);
    }

    private void setAudioStateTick(AudioState state, int tick)
    {
        this.tick = tick;

        if (this.audioShift.get() < 0 && tick < -this.audioShift.get())
        {
            this.stopAudio();

            return;
        }

        this.audioState = state;

        this.sendAudioState(state, Blockbuster.audioSync.get());
    }

    public void update()
    {
        if (this.audioShift.get() < 0 && this.tick >= -this.audioShift.get() && !this.isPlaying())
        {
            this.startAudio(this.tick);
        }

        this.tick++;
    }

    private void sendAudioState(AudioState state, boolean sync)
    {
        if (!this.hasAudio())
        {
            return;
        }

        for (ServerPlayer player : this.serverPlayers())
        {
            this.sendAudioStateToPlayer(state, (sync) ? new LatencyTimer() : null, player);
        }
    }

    public void syncPlayer(ServerPlayer player)
    {
        AudioState state = this.audioState;

        switch (this.audioState)
        {
            case PAUSE:
                state = AudioState.PAUSE_SET;
                break;
            case RESUME:
                state = AudioState.RESUME_SET;
                break;
        }

        this.sendAudioStateToPlayer(state, (Blockbuster.audioSync.get()) ? new LatencyTimer() : null, player);
    }

    private void sendAudioStateToPlayer(AudioState state, @Nullable LatencyTimer latencyTimer, ServerPlayer player)
    {
        if (!this.hasAudio())
        {
            return;
        }

        int shift = 0;

        switch (state)
        {
            case REWIND:
            case RESUME_SET:
            case PAUSE_SET:
            case SET:
                shift = this.tick;
                break;
            case PAUSE:
            case STOP:
                shift = -this.audioShift.get();
                break;
        }

        PacketAudio packet = new PacketAudio(this.audio.get(), state, shift + this.audioShift.get(), latencyTimer);

        this.sendPacket(packet, player);
    }

    protected Iterable<ServerPlayer> serverPlayers()
    {
        return ForgeUtils.getServerPlayers();
    }

    protected void sendPacket(PacketAudio packet, ServerPlayer player)
    {
        if (player != null)
        {
            Dispatcher.sendTo(packet, player);
        }
    }

    @Override
    public AudioHandler copy()
    {
        AudioHandler clone = new AudioHandler();

        clone.copy(this);

        return clone;
    }

    @Override
    public void copy(AudioHandler origin)
    {
        this.audio.copy(origin.audio);
        this.audioState = origin.audioState;
        this.audioShift.copy(origin.audioShift);
        this.tick = origin.tick;
    }

    @Override
    public void fromNBT(CompoundTag compound)
    {
        this.audio.set(compound.contains("Audio") ? compound.getString("Audio") : "");

        if (compound.contains("AudioShift"))
        {
            /* Older files stored the shift as a float in seconds; convert to
             * ticks (seconds * 20). Newer files store it as an int in ticks. */
            if (compound.get("AudioShift") instanceof FloatTag)
            {
                this.audioShift.set((int) (compound.getFloat("AudioShift") * 20));
            }
            else
            {
                this.audioShift.set(compound.getInt("AudioShift"));
            }
        }
    }

    @Override
    public CompoundTag toNBT(CompoundTag compound)
    {
        if (this.audio.hasChanged())
        {
            compound.put("Audio", this.audio.valueToNBT());
        }

        if (this.audioShift.hasChanged())
        {
            compound.put("AudioShift", this.audioShift.valueToNBT());
        }

        return compound;
    }

    @Override
    public void fromBytes(ByteBuf byteBuf)
    {
        this.audio.fromBytes(byteBuf);
        this.audioShift.fromBytes(byteBuf);
    }

    @Override
    public void toBytes(ByteBuf byteBuf)
    {
        this.audio.toBytes(byteBuf);
        this.audioShift.toBytes(byteBuf);
    }
}
