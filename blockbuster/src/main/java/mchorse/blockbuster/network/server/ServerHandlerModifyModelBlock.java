package mchorse.blockbuster.network.server;

import mchorse.blockbuster.common.block.BlockModel;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketModifyModelBlock;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ServerHandlerModifyModelBlock extends ServerMessageHandler<PacketModifyModelBlock>
{
    @Override
    public void run(ServerPlayer player, PacketModifyModelBlock message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        if (message.model == null)
        {
            return;
        }

        ServerLevel world = player.serverLevel();
        BlockEntity te = getBlockEntitySafely(world, message.pos);

        if (te instanceof TileEntityModel model)
        {
            model.copyData(message.model, false);

            BlockState state = world.getBlockState(message.pos);

            if (state.getBlock() instanceof BlockModel)
            {
                world.setBlock(message.pos,
                    state.setValue(BlockModel.LIGHT, model.getSettings().getLightValue()),
                    Block.UPDATE_CLIENTS);
            }

            Dispatcher.sendToDimension(message, world);
        }
    }
}
