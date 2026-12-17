package mchorse.mclib.network;

import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractMessageHandler<T extends IMessage>
{
    public abstract IMessage handleClientMessage(final T message);

    public abstract IMessage handleServerMessage(final ServerPlayer player, final T message);
}
