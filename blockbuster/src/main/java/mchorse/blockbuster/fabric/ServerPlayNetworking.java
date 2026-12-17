package mchorse.blockbuster.fabric;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ServerPlayNetworking
{
    private ServerPlayNetworking()
    {}

    @FunctionalInterface
    public interface PlayChannelHandler
    {
        void receive(MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl handler, FriendlyByteBuf buf, PacketSender responseSender);
    }

    public static boolean registerGlobalReceiver(ResourceLocation channel, PlayChannelHandler handler)
    {
        FabricNetworking.declareChannel(channel);

        return FabricNetworking.SERVER.putIfAbsent(channel, handler) == null;
    }

    public static void send(ServerPlayer player, ResourceLocation channel, FriendlyByteBuf buf)
    {
        PacketDistributor.sendToPlayer(player, FabricNetworking.payload(channel, buf));
    }
}
