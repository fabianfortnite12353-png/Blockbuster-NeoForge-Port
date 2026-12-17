package mchorse.blockbuster.fabric;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

public final class ClientPlayConnectionEvents
{
    public static final Event<Join> JOIN = EventFactory.voidEvent(Join.class);
    public static final Event<Disconnect> DISCONNECT = EventFactory.voidEvent(Disconnect.class);

    @FunctionalInterface
    public interface Join
    {
        void onPlayReady(ClientPacketListener handler, PacketSender sender, Minecraft client);
    }

    @FunctionalInterface
    public interface Disconnect
    {
        void onPlayDisconnect(ClientPacketListener handler, Minecraft client);
    }
}
