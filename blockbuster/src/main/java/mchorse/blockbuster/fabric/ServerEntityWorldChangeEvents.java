package mchorse.blockbuster.fabric;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class ServerEntityWorldChangeEvents
{
    public static final Event<AfterPlayerChange> AFTER_PLAYER_CHANGE_WORLD = EventFactory.voidEvent(AfterPlayerChange.class);

    @FunctionalInterface
    public interface AfterPlayerChange
    {
        void afterChangeWorld(ServerPlayer player, ServerLevel origin, ServerLevel destination);
    }
}
