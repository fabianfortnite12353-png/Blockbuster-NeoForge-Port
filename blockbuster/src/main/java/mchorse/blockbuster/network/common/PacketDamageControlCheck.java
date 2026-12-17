package mchorse.blockbuster.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;
import net.minecraft.core.BlockPos;

public class PacketDamageControlCheck implements IMessage
{
    public BlockPos pointPos;

    public PacketDamageControlCheck()
    {
        this.pointPos = null;
    }

    public PacketDamageControlCheck(BlockPos pointPos)
    {
        this.pointPos = pointPos;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        boolean havePointPos = buf.readBoolean();
        int x = buf.readInt();
        int y = buf.readInt();
        int z = buf.readInt();

        if (havePointPos)
        {
            this.pointPos = new BlockPos(x, y, z);
        }
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeBoolean(this.pointPos != null);
        buf.writeInt(this.pointPos != null ? this.pointPos.getX() : 0);
        buf.writeInt(this.pointPos != null ? this.pointPos.getY() : 0);
        buf.writeInt(this.pointPos != null ? this.pointPos.getZ() : 0);
    }
}
