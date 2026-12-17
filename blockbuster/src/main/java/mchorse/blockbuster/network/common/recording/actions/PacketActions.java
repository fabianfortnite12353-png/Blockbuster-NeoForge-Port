package mchorse.blockbuster.network.common.recording.actions;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.ActionRegistry;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import java.util.ArrayList;
import java.util.List;

public class PacketActions implements IMessage
{
    public String filename;
    public List<List<Action>> actions;
    public boolean open;

    public PacketActions()
    {
        this.actions = new ArrayList<List<Action>>();
    }

    public PacketActions(String filename, List<List<Action>> actions, boolean open)
    {
        this.filename = filename;
        this.actions = actions;
        this.open = open;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.filename = ForgeByteBufUtils.readUTF8String(buf);

        for (int i = 0, c = buf.readInt(); i < c; i++)
        {
            int count = buf.readByte();

            if (count != 0)
            {
                List<Action> actions = new ArrayList<Action>();

                for (int j = 0; j < count; j++)
                {
                    Action action = ActionRegistry.fromByteBuf(pbuf);

                    if (action != null)
                    {
                        actions.add(action);
                    }
                }

                this.actions.add(actions);
            }
            else
            {
                this.actions.add(null);
            }
        }

        this.open = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        ForgeByteBufUtils.writeUTF8String(buf, this.filename);
        buf.writeInt(this.actions.size());

        for (List<Action> list : this.actions)
        {
            int count = list == null ? 0 : list.size();

            if (count > Byte.MAX_VALUE)
            {
                Blockbuster.LOGGER.warn("PacketActions: tick has {} actions (> 127) - byte count will sign-wrap on the wire", count);
            }

            buf.writeByte(count);

            if (count != 0)
            {
                for (Action action : list)
                {
                    ActionRegistry.toByteBuf(action, pbuf);
                }
            }
        }

        buf.writeBoolean(this.open);
    }
}
