package mchorse.blockbuster.network.common.structure;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class PacketStructure implements IMessage
{
    public String name = "";
    public CompoundTag tag;

    public PacketStructure()
    {}

    public PacketStructure(String name, CompoundTag tag)
    {
        this.name = name;
        this.tag = tag;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.name = ForgeByteBufUtils.readUTF8String(pbuf);
        this.tag = NBTUtils.readInfiniteTag(pbuf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.name);
        ForgeByteBufUtils.writeTag(buf, this.tag);
    }
}
