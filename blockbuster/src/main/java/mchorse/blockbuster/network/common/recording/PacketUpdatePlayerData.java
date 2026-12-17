package mchorse.blockbuster.network.common.recording;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketUpdatePlayerData implements IMessage
{
    public String record = "";

    public PacketUpdatePlayerData()
    {}

    public PacketUpdatePlayerData(String record)
    {
        this.record = record;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.record = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.record);
    }
}
