package mchorse.blockbuster.fabric;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public final class ServerWorldEvents
{
    public static final Event<Load> LOAD = EventFactory.voidEvent(Load.class);
    public static final Event<Unload> UNLOAD = EventFactory.voidEvent(Unload.class);

    @FunctionalInterface
    public interface Load
    {
        void onWorldLoad(MinecraftServer server, ServerLevel world);
    }

    @FunctionalInterface
    public interface Unload
    {
        void onWorldUnload(MinecraftServer server, ServerLevel world);
    }
}
