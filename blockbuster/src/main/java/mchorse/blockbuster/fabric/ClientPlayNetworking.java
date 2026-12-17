package mchorse.blockbuster.fabric;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ClientPlayNetworking
{
    private ClientPlayNetworking()
    {}

    @FunctionalInterface
    public interface PlayChannelHandler
    {
        void receive(Minecraft client, ClientPacketListener handler, FriendlyByteBuf buf, PacketSender responseSender);
    }

    public static boolean registerGlobalReceiver(ResourceLocation channel, PlayChannelHandler handler)
    {
        FabricNetworking.declareChannel(channel);

        return FabricNetworking.CLIENT.putIfAbsent(channel, handler) == null;
    }

    public static void send(ResourceLocation channel, FriendlyByteBuf buf)
    {
        PacketDistributor.sendToServer(FabricNetworking.payload(channel, buf));
    }
}
