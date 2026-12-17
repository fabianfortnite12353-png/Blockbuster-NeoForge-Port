package mchorse.blockbuster.capabilities.recording;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public class RecordingStorage
{
    public static void writeNBT(IRecording instance, CompoundTag tag)
    {
        tag.putString("Scene", instance.getLastScene());
    }

    public static void readNBT(IRecording instance, CompoundTag tag)
    {
        if (tag != null && tag.contains("Scene", Tag.TAG_STRING))
        {
            instance.setLastScene(tag.getString("Scene"));
        }
    }
}
