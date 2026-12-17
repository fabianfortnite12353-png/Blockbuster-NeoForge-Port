package mchorse.blockbuster.network;

import mchorse.mclib.network.AbstractDispatcher;
import mchorse.mclib.network.mclib.client.AbstractClientHandlerAnswer;
import mchorse.mclib.utils.NextTickQueue;
import net.minecraft.network.FriendlyByteBuf;

public final class ClientNetworkState
{
    private static volatile boolean isBlockbusterOnServer;
    private static volatile String serverVersion = "";

    private ClientNetworkState()
    {}

    public static boolean isBlockbusterOnServer()
    {
        return isBlockbusterOnServer;
    }

    public static String getServerVersion()
    {
        return serverVersion;
    }

    public static void onHandshake(FriendlyByteBuf buf)
    {
        isBlockbusterOnServer = true;

        try
        {
            serverVersion = buf.readUtf();
        }
        catch (RuntimeException e)
        {
            serverVersion = "";
        }
    }

    public static void resetHandshake()
    {
        isBlockbusterOnServer = false;
        serverVersion = "";

        /* all client-side connection-scoped pools reset in one place */
        AbstractDispatcher.resetAllClientState();
        AbstractClientHandlerAnswer.resetAll();
        NextTickQueue.CLIENT.clear();
    }
}
