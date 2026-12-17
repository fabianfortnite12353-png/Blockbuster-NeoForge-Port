package mchorse.blockbuster.commands.modelblock;

import mchorse.blockbuster.commands.BBCommandBase;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.mclib.network.IMessage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import mchorse.mclib.commands.utils.CommandException;

public abstract class SubCommandModelBlockBase extends BBCommandBase
{
    @Override
    public int getRequiredArgs()
    {
        return 3;
    }

    public TileEntityModel getModelBlock(CommandSourceStack sender, String[] args) throws CommandException
    {
        int x = parseInt(args[0]);
        int y = parseInt(args[1]);
        int z = parseInt(args[2]);

        Level world = sender.getLevel();
        BlockEntity tile = world.getBlockEntity(new BlockPos(x, y, z));

        if (tile instanceof TileEntityModel)
        {
            return (TileEntityModel) tile;
        }

        throw new CommandException("modelblock.missing", x, y, z);
    }

    protected static void broadcastAround(CommandSourceStack sender, BlockPos pos, IMessage message)
    {
        ServerLevel world = sender.getLevel();

        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();
        double radiusSq = 64.0D * 64.0D;

        for (ServerPlayer player : world.players())
        {
            if (player.distanceToSqr(x, y, z) <= radiusSq)
            {
                Dispatcher.sendTo(message, player);
            }
        }
    }
}
