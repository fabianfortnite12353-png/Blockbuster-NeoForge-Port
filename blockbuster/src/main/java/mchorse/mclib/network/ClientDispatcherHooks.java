package mchorse.mclib.network;

import mchorse.blockbuster.fabric.ClientPlayNetworking;
import net.minecraft.resources.ResourceLocation;

public final class ClientDispatcherHooks
{
    private ClientDispatcherHooks()
    {}

    public static void install()
    {
        AbstractDispatcher.setClientSender(ClientPlayNetworking::send);
    }

    public static void registerClientReceivers(AbstractDispatcher dispatcher)
    {
        for (ResourceLocation channel : dispatcher.getClientChannels())
        {
            ClientPlayNetworking.registerGlobalReceiver(channel, (client, handler, buf, responseSender) -> dispatcher.receiveClient(channel, buf));
        }

        ResourceLocation chunk = dispatcher.getChunkChannel();

        ClientPlayNetworking.registerGlobalReceiver(chunk, (client, handler, buf, responseSender) -> dispatcher.receiveClient(chunk, buf));
    }
}
