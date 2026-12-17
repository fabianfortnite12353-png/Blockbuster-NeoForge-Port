package mchorse.blockbuster.fabric;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public final class ServerTickEvents
{
    public static final Event<StartTick> START_SERVER_TICK = EventFactory.voidEvent(StartTick.class);
    public static final Event<EndTick> END_SERVER_TICK = EventFactory.voidEvent(EndTick.class);
    public static final Event<StartWorldTick> START_WORLD_TICK = EventFactory.voidEvent(StartWorldTick.class);
    public static final Event<EndWorldTick> END_WORLD_TICK = EventFactory.voidEvent(EndWorldTick.class);

    @FunctionalInterface
    public interface StartTick
    {
        void onStartTick(MinecraftServer server);
    }

    @FunctionalInterface
    public interface EndTick
    {
        void onEndTick(MinecraftServer server);
    }

    @FunctionalInterface
    public interface StartWorldTick
    {
        void onStartTick(ServerLevel world);
    }

    @FunctionalInterface
    public interface EndWorldTick
    {
        void onEndTick(ServerLevel world);
    }
}
