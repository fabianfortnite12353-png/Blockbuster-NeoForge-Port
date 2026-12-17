package mchorse.blockbuster.fabric;

import net.minecraft.server.MinecraftServer;

public final class ServerLifecycleEvents
{
    public static final Event<ServerStarting> SERVER_STARTING = EventFactory.voidEvent(ServerStarting.class);
    public static final Event<ServerStarted> SERVER_STARTED = EventFactory.voidEvent(ServerStarted.class);
    public static final Event<ServerStopping> SERVER_STOPPING = EventFactory.voidEvent(ServerStopping.class);
    public static final Event<ServerStopped> SERVER_STOPPED = EventFactory.voidEvent(ServerStopped.class);

    @FunctionalInterface
    public interface ServerStarting
    {
        void onServerStarting(MinecraftServer server);
    }

    @FunctionalInterface
    public interface ServerStarted
    {
        void onServerStarted(MinecraftServer server);
    }

    @FunctionalInterface
    public interface ServerStopping
    {
        void onServerStopping(MinecraftServer server);
    }

    @FunctionalInterface
    public interface ServerStopped
    {
        void onServerStopped(MinecraftServer server);
    }
}
