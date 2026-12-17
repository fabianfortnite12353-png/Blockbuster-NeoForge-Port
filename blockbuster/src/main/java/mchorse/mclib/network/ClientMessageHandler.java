package mchorse.mclib.network;

import java.util.concurrent.Executor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;

public abstract class ClientMessageHandler<T extends IMessage> extends AbstractMessageHandler<T>
{
    public abstract void run(final LocalPlayer player, final T message);

    @Override
    public IMessage handleClientMessage(final T message)
    {
        this.getExecutor().execute(() -> ClientMessageHandler.this.run(this.getPlayer(), message));

        return null;
    }

    @Override
    public final IMessage handleServerMessage(final ServerPlayer player, final T message)
    {
        return null;
    }

    protected Executor getExecutor()
    {
        Minecraft client = Minecraft.getInstance();

        return client != null ? client : Runnable::run;
    }

    protected LocalPlayer getPlayer()
    {
        Minecraft client = Minecraft.getInstance();

        return client != null ? client.player : null;
    }
}
