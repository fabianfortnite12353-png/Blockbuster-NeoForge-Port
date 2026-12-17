package mchorse.mclib.network;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.concurrent.Executor;

public abstract class ServerMessageHandler<T extends IMessage> extends AbstractMessageHandler<T>
{
    public abstract void run(final ServerPlayer player, final T message);

    @Override
    public IMessage handleServerMessage(final ServerPlayer player, final T message)
    {
        this.getExecutor(player).execute(() -> ServerMessageHandler.this.run(player, message));

        return null;
    }

    @Override
    public final IMessage handleClientMessage(final T message)
    {
        return null;
    }

    protected Executor getExecutor(ServerPlayer player)
    {
        MinecraftServer server = player != null ? player.getServer() : AbstractDispatcher.getServer();

        return server != null ? server : Runnable::run;
    }

    protected BlockEntity getTE(ServerPlayer player, BlockPos pos)
    {
        return getBlockEntitySafely(player.level(), pos);
    }

    public static BlockEntity getBlockEntitySafely(Level world, BlockPos pos)
    {
        if (world != null && world.hasChunkAt(pos))
        {
            return world.getBlockEntity(pos);
        }

        return null;
    }
}
