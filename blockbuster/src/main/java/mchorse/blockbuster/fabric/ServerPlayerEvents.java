package mchorse.blockbuster.fabric;

import net.minecraft.server.level.ServerPlayer;

public final class ServerPlayerEvents
{
    public static final Event<CopyFrom> COPY_FROM = EventFactory.voidEvent(CopyFrom.class);

    @FunctionalInterface
    public interface CopyFrom
    {
        void copyFromPlayer(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive);
    }
}
