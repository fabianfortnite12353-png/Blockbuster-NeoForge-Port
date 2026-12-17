package mchorse.aperture.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketRemoveCameraProfile implements IMessage
{
    public String profile;

    public PacketRemoveCameraProfile()
    {}

    public PacketRemoveCameraProfile(String from)
    {
        this.profile = from;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.profile = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.profile);
    }
}
