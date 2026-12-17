package mchorse.blockbuster.network.common.guns;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public class PacketGunReloading implements IMessage
{
    public ItemStack stack;
    public int id;

    public PacketGunReloading()
    {}

    public PacketGunReloading(ItemStack stack, int id)
    {
        this.stack = stack;
        this.id = id;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.stack = mchorse.blockbuster.utils.StackNBT.readStack(pbuf);
        this.id = pbuf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        mchorse.blockbuster.utils.StackNBT.writeStack(pbuf, this.stack);
        pbuf.writeInt(this.id);
    }
}
