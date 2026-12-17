package mchorse.blockbuster.network.common.guns;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;

public class PacketZoomCommand implements IMessage
{
    public int entity;
    public boolean zoomOn;

    public PacketZoomCommand()
    {}

    public PacketZoomCommand(int entity, boolean zoomOn)
    {
        this.entity = entity;
        this.zoomOn = zoomOn;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.entity = buf.readInt();
        this.zoomOn = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeInt(this.entity);
        buf.writeBoolean(this.zoomOn);
    }
}
