package mchorse.blockbuster.mixin;

import mchorse.blockbuster.capabilities.recording.IRecording;
import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.capabilities.recording.RecordingHolder;
import mchorse.blockbuster.capabilities.recording.RecordingStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityRecordingMixin implements RecordingHolder
{
    @Unique
    private static final String BLOCKBUSTER$RECORDING_KEY = "blockbuster:recording_capability";

    @Unique
    private IRecording blockbuster$recording;

    @Override
    public IRecording blockbuster$getRecording()
    {
        if (this.blockbuster$recording == null)
        {
            this.blockbuster$recording = new Recording();
        }

        return this.blockbuster$recording;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void blockbuster$writeRecording(CompoundTag nbt, CallbackInfo info)
    {
        CompoundTag tag = new CompoundTag();

        RecordingStorage.writeNBT(this.blockbuster$getRecording(), tag);

        nbt.put(BLOCKBUSTER$RECORDING_KEY, tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void blockbuster$readRecording(CompoundTag nbt, CallbackInfo info)
    {
        CompoundTag tag = null;

        if (nbt.contains(BLOCKBUSTER$RECORDING_KEY, Tag.TAG_COMPOUND))
        {
            tag = nbt.getCompound(BLOCKBUSTER$RECORDING_KEY);
        }
        else if (nbt.contains("ForgeCaps", Tag.TAG_COMPOUND))
        {
            CompoundTag caps = nbt.getCompound("ForgeCaps");

            if (caps.contains(BLOCKBUSTER$RECORDING_KEY, Tag.TAG_COMPOUND))
            {
                tag = caps.getCompound(BLOCKBUSTER$RECORDING_KEY);
            }
        }

        RecordingStorage.readNBT(this.blockbuster$getRecording(), tag);
    }
}
