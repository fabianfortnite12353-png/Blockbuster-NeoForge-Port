package mchorse.mclib.network;

import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class ForgeByteBufUtils
{
    public static String readUTF8String(ByteBuf from)
    {
        int length = new FriendlyByteBuf(from).readVarInt();
        byte[] bytes = new byte[length];

        from.readBytes(bytes);

        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static void writeUTF8String(ByteBuf to, String string)
    {
        byte[] bytes = string.getBytes(StandardCharsets.UTF_8);

        new FriendlyByteBuf(to).writeVarInt(bytes.length);
        to.writeBytes(bytes);
    }

    public static CompoundTag readTag(ByteBuf from)
    {
        if (!from.isReadable())
        {
            return null;
        }

        return new FriendlyByteBuf(from).readNbt();
    }

    public static void writeTag(ByteBuf to, CompoundTag tag)
    {
        new FriendlyByteBuf(to).writeNbt(tag);
    }
}
