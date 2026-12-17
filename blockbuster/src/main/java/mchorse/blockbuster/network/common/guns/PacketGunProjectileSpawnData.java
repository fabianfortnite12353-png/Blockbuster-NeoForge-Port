package mchorse.blockbuster.network.common.guns;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class PacketGunProjectileSpawnData implements IMessage
{
    public int entity;
    public CompoundTag props;
    public CompoundTag morph;
    public double initMX;
    public double initMY;
    public double initMZ;

    public PacketGunProjectileSpawnData()
    {}

    public PacketGunProjectileSpawnData(int entity, CompoundTag props, CompoundTag morph, double initMX, double initMY, double initMZ)
    {
        this.entity = entity;
        this.props = props;
        this.morph = morph;
        this.initMX = initMX;
        this.initMY = initMY;
        this.initMZ = initMZ;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.entity = pbuf.readInt();

        if (pbuf.readBoolean())
        {
            this.props = NBTUtils.readInfiniteTag(pbuf);
        }

        if (pbuf.readBoolean())
        {
            this.morph = NBTUtils.readInfiniteTag(pbuf);
        }

        this.initMX = pbuf.readDouble();
        this.initMY = pbuf.readDouble();
        this.initMZ = pbuf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeInt(this.entity);

        buf.writeBoolean(this.props != null);

        if (this.props != null)
        {
            ForgeByteBufUtils.writeTag(buf, this.props);
        }

        buf.writeBoolean(this.morph != null);

        if (this.morph != null)
        {
            ForgeByteBufUtils.writeTag(buf, this.morph);
        }

        buf.writeDouble(this.initMX);
        buf.writeDouble(this.initMY);
        buf.writeDouble(this.initMZ);
    }
}
