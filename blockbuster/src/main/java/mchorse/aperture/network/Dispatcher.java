package mchorse.aperture.network;

import mchorse.aperture.Aperture;
import mchorse.aperture.network.common.PacketAperture;
import mchorse.aperture.network.common.PacketCameraProfile;
import mchorse.aperture.network.common.PacketCameraProfileList;
import mchorse.aperture.network.common.PacketCameraReset;
import mchorse.aperture.network.common.PacketCameraState;
import mchorse.aperture.network.common.PacketLoadCameraProfile;
import mchorse.aperture.network.common.PacketRemoveCameraProfile;
import mchorse.aperture.network.common.PacketRenameCameraProfile;
import mchorse.aperture.network.common.PacketRequestCameraProfiles;
import mchorse.aperture.network.server.ServerHandlerCameraProfile;
import mchorse.aperture.network.server.ServerHandlerCameraReset;
import mchorse.aperture.network.server.ServerHandlerLoadCameraProfile;
import mchorse.aperture.network.server.ServerHandlerRemoveCameraProfile;
import mchorse.aperture.network.server.ServerHandlerRenameCameraProfile;
import mchorse.aperture.network.server.ServerHandlerRequestCameraProfiles;
import mchorse.mclib.network.AbstractDispatcher;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.network.Side;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class Dispatcher
{
    private static final String CLIENT = "mchorse.aperture.network.client.";

    public static final AbstractDispatcher DISPATCHER = new AbstractDispatcher(Aperture.MOD_ID)
    {
        @Override
        public void register()
        {
            register(PacketAperture.class, CLIENT + "ClientHandlerAperture", Side.CLIENT);

            register(PacketCameraProfile.class, CLIENT + "ClientHandlerCameraProfile", Side.CLIENT);
            register(PacketCameraProfile.class, ServerHandlerCameraProfile.class, Side.SERVER);
            register(PacketCameraReset.class, ServerHandlerCameraReset.class, Side.SERVER);
            register(PacketCameraState.class, CLIENT + "ClientHandlerCameraState", Side.CLIENT);
            register(PacketLoadCameraProfile.class, ServerHandlerLoadCameraProfile.class, Side.SERVER);
            register(PacketRequestCameraProfiles.class, ServerHandlerRequestCameraProfiles.class, Side.SERVER);
            register(PacketCameraProfileList.class, CLIENT + "ClientHandlerCameraProfileList", Side.CLIENT);

            register(PacketRenameCameraProfile.class, CLIENT + "ClientHandlerRenameCameraProfile", Side.CLIENT);
            register(PacketRenameCameraProfile.class, ServerHandlerRenameCameraProfile.class, Side.SERVER);

            register(PacketRemoveCameraProfile.class, CLIENT + "ClientHandlerRemoveCameraProfile", Side.CLIENT);
            register(PacketRemoveCameraProfile.class, ServerHandlerRemoveCameraProfile.class, Side.SERVER);
        }
    };

    private static boolean registered;

    /**
     * Send message to players who are tracking given entity
     */
    public static void sendToTracked(Entity entity, IMessage message)
    {
        DISPATCHER.sendToTracked(entity, message);
    }

    /**
     * Send message to given player
     */
    public static void sendTo(IMessage message, ServerPlayer player)
    {
        DISPATCHER.sendTo(message, player);
    }

    /**
     * Send message to the server
     */
    public static void sendToServer(IMessage message)
    {
        DISPATCHER.sendToServer(message);
    }

    public static synchronized void register()
    {
        if (registered)
        {
            return;
        }

        registered = true;

        DISPATCHER.register();
    }
}
