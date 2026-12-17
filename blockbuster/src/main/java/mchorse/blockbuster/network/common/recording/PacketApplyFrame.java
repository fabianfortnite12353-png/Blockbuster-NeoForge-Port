package mchorse.blockbuster.network.common.recording;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.mclib.network.IMessage;
import net.minecraft.network.FriendlyByteBuf;

public class PacketApplyFrame implements IMessage
{
    private Frame frame;
    private int entityID;

    public PacketApplyFrame()
    {}

    public PacketApplyFrame(Frame frame, int entityID)
    {
        this.frame = frame;
        this.entityID = entityID;
    }

    public Frame getFrame()
    {
        return this.frame.copy();
    }

    public int getEntityID()
    {
        return this.entityID;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf packet = new FriendlyByteBuf(buf);

        if (packet.readBoolean())
        {
            this.frame = new Frame();

            this.frame.fromBytes(packet);
        }

        this.entityID = packet.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf packet = new FriendlyByteBuf(buf);

        packet.writeBoolean(this.frame != null);

        if (this.frame != null)
        {
            this.frame.toBytes(packet);
        }

        packet.writeInt(this.entityID);
    }
}
