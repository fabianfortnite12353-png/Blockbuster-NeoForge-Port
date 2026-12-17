package mchorse.mclib.utils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.handler.codec.EncoderException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import javax.vecmath.Vector3f;
import java.io.IOException;

public class NBTUtils
{
    public static CompoundTag legacyCopy(CompoundTag compound)
    {
        CompoundTag copy = new CompoundTag();

        for (String key : compound.getAllKeys())
        {
            copy.put(key, legacyCopy(compound.get(key)));
        }

        return copy;
    }

    public static Tag legacyCopy(Tag element)
    {
        if (element instanceof CompoundTag)
        {
            return legacyCopy((CompoundTag) element);
        }

        if (element instanceof ListTag)
        {
            ListTag list = (ListTag) element;
            ListTag copy = new ListTag();

            for (int i = 0; i < list.size(); i++)
            {
                copy.add(legacyCopy(list.get(i)));
            }

            return copy;
        }

        return element.copy();
    }

    public static void readFloatList(ListTag list, float[] array)
    {
        int count = Math.min(array.length, list.size());

        for (int i = 0; i < count; i++)
        {
            array[i] = list.getFloat(i);
        }
    }

    public static ListTag writeFloatList(ListTag list, float[] array)
    {
        for (int i = 0; i < array.length; i++)
        {
            list.add(FloatTag.valueOf(array[i]));
        }

        return list;
    }

    public static void readFloatList(ListTag list, Vector3f vector)
    {
        if (list.size() != 3)
        {
            return;
        }

        vector.x = list.getFloat(0);
        vector.y = list.getFloat(1);
        vector.z = list.getFloat(2);
    }

    public static ListTag writeFloatList(ListTag list, Vector3f vector)
    {
        list.add(FloatTag.valueOf(vector.x));
        list.add(FloatTag.valueOf(vector.y));
        list.add(FloatTag.valueOf(vector.z));

        return list;
    }

    public static CompoundTag readInfiniteTag(ByteBuf buf)
    {
        int i = buf.readerIndex();
        byte b0 = buf.readByte();

        if (b0 == 0)
        {
            return null;
        }
        else
        {
            buf.readerIndex(i);

            try
            {
                return NbtIo.read(new ByteBufInputStream(buf), NbtAccounter.unlimitedHeap());
            }
            catch (IOException ioexception)
            {
                throw new EncoderException(ioexception);
            }
        }
    }

    public static CompoundTag readInfiniteTag(FriendlyByteBuf buf)
    {
        Tag element = buf.readNbt(NbtAccounter.unlimitedHeap());

        return element instanceof CompoundTag ? (CompoundTag) element : null;
    }

    public static CompoundTag parseSnbtCompound(String snbt)
    {
        if (snbt == null)
        {
            return null;
        }

        try
        {
            return TagParser.parseTag(snbt);
        }
        catch (Exception e)
        {}

        try
        {
            return TagParser.parseTag(stripListIndices(snbt));
        }
        catch (Exception e)
        {}

        return null;
    }

    public static String stripListIndices(String snbt)
    {
        return snbt.replaceAll("([\\[,])\\s*\\d+\\s*:", "$1");
    }
}
