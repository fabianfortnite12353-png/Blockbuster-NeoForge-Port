package mchorse.mclib.network.mclib.common;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.ItemStackIO;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class PacketDropItem implements IMessage
{
    public ItemStack stack = ItemStack.EMPTY;

    public PacketDropItem()
    {}

    public PacketDropItem(ItemStack stack)
    {
        this.stack = stack;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        CompoundTag tagCompound = ForgeByteBufUtils.readTag(buf);

        if (tagCompound != null)
        {
            this.stack = ItemStackIO.fromTag(tagCompound);
        }
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        if (!this.stack.isEmpty())
        {
            ForgeByteBufUtils.writeTag(buf, ItemStackIO.toTag(this.stack));
        }
    }
}
