package mchorse.blockbuster.fabric;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public final class ServerPlayConnectionEvents
{
    public static final Event<Join> JOIN = EventFactory.voidEvent(Join.class);
    public static final Event<Disconnect> DISCONNECT = EventFactory.voidEvent(Disconnect.class);

    @FunctionalInterface
    public interface Join
    {
        void onPlayReady(ServerGamePacketListenerImpl handler, PacketSender sender, MinecraftServer server);
    }

    @FunctionalInterface
    public interface Disconnect
    {
        void onPlayDisconnect(ServerGamePacketListenerImpl handler, MinecraftServer server);
    }
}
