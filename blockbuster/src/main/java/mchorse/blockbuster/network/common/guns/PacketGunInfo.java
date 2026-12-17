package mchorse.blockbuster.network.common.guns;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class PacketGunInfo implements IMessage
{
    public CompoundTag tag;
    public int entity;

    public PacketGunInfo()
    {
        this.tag = new CompoundTag();
    }

    public PacketGunInfo(CompoundTag tag, int entity)
    {
        this.tag = tag;
        this.entity = entity;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.tag = NBTUtils.readInfiniteTag(pbuf);
        this.entity = pbuf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeTag(buf, this.tag);
        buf.writeInt(this.entity);
    }
}
