package mchorse.blockbuster.network.client;

import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.network.common.PacketModifyModelBlock;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ClientHandlerModifyModelBlock extends ClientMessageHandler<PacketModifyModelBlock>
{
    public static boolean withinRange(int blockRange, BlockPos pos, BlockPos playerPos)
    {
        BlockPos a = pos.subtract(playerPos);

        return Math.abs(a.getX()) <= blockRange && Math.abs(a.getZ()) <= blockRange;
    }

    @Override
    public void run(LocalPlayer player, PacketModifyModelBlock message)
    {
        int blockRange = Minecraft.getInstance().options.renderDistance().get() * 16;

        if (!withinRange(blockRange, message.pos, player.blockPosition()))
        {
            return;
        }

        BlockEntity tile = player.level().getBlockEntity(message.pos);

        if (tile instanceof TileEntityModel model)
        {
            model.copyData(message.model, message.merge);

            if (model.entity != null)
            {
                model.entity.tickCount = 0;
            }
        }
    }
}
