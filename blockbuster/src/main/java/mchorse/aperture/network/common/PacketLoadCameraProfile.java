package mchorse.aperture.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketLoadCameraProfile implements IMessage
{
    public String filename;
    public boolean force;

    public PacketLoadCameraProfile()
    {}

    public PacketLoadCameraProfile(String filename, boolean force)
    {
        this.filename = filename;
        this.force = force;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.filename = ForgeByteBufUtils.readUTF8String(buf);
        this.force = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.filename);
        buf.writeBoolean(this.force);
    }
}
