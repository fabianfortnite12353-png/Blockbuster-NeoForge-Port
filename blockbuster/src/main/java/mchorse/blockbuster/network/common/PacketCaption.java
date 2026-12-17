package mchorse.blockbuster.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import net.minecraft.network.chat.Component;

public class PacketCaption implements IMessage
{
    public Component caption;

    public PacketCaption()
    {}

    public PacketCaption(Component caption)
    {
        this.caption = caption;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        if (buf.readBoolean())
        {
            this.caption = Component.Serializer.fromJson(ForgeByteBufUtils.readUTF8String(buf), mchorse.blockbuster.utils.RegistryHelper.provider());
        }
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeBoolean(this.caption != null);

        if (this.caption != null)
        {
            ForgeByteBufUtils.writeUTF8String(buf, Component.Serializer.toJson(this.caption, mchorse.blockbuster.utils.RegistryHelper.provider()));
        }
    }
}
