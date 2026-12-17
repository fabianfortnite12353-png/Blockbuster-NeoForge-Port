package mchorse.blockbuster.network.common.recording;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import java.util.ArrayList;
import java.util.List;

public abstract class PacketFrames implements IMessage
{
    public String filename;
    public int preDelay;
    public int postDelay;
    public List<Frame> frames;

    public PacketFrames()
    {}

    public PacketFrames(String filename, int preDelay, int postDelay, List<Frame> frames)
    {
        this.filename = filename;
        this.preDelay = preDelay;
        this.postDelay = postDelay;
        this.frames = frames;
    }

    /** Wrap a raw ByteBuf as a PacketByteBuf without copying (shared indices). */
    protected static FriendlyByteBuf wrap(ByteBuf buf)
    {
        return buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = wrap(buf);
        List<Frame> frames = new ArrayList<Frame>();

        this.filename = ForgeByteBufUtils.readUTF8String(buf);
        this.preDelay = buf.readInt();
        this.postDelay = buf.readInt();

        if (buf.readBoolean())
        {
            int count = buf.readInt();

            for (int i = 0; i < count; i++)
            {
                Frame frame = new Frame();

                frame.fromBytes(pbuf);
                frames.add(frame);
            }

            this.frames = frames;
        }
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = wrap(buf);

        ForgeByteBufUtils.writeUTF8String(buf, this.filename);
        buf.writeInt(this.preDelay);
        buf.writeInt(this.postDelay);
        buf.writeBoolean(this.frames != null);

        if (this.frames != null)
        {
            buf.writeInt(this.frames.size());

            for (Frame frame : this.frames)
            {
                frame.toBytes(pbuf);
            }
        }
    }
}
