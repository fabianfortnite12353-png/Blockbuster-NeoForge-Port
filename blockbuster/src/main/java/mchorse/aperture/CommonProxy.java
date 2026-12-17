package mchorse.aperture;

import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.CameraUtils;
import mchorse.aperture.camera.FixtureRegistry;
import mchorse.aperture.camera.ModifierRegistry;
import mchorse.aperture.camera.destination.ServerDestination;
import mchorse.aperture.network.Dispatcher;
import mchorse.aperture.network.common.PacketAperture;
import mchorse.aperture.network.common.PacketCameraProfile;
import mchorse.aperture.network.common.PacketCameraState;
import mchorse.aperture.network.common.PacketLoadCameraProfile;
import mchorse.aperture.network.common.PacketRemoveCameraProfile;
import mchorse.aperture.network.common.PacketRenameCameraProfile;
import mchorse.aperture.camera.fixtures.CircularFixture;
import mchorse.aperture.camera.fixtures.DollyFixture;
import mchorse.aperture.camera.fixtures.IdleFixture;
import mchorse.aperture.camera.fixtures.KeyframeFixture;
import mchorse.aperture.camera.fixtures.ManualFixture;
import mchorse.aperture.camera.fixtures.NullFixture;
import mchorse.aperture.camera.fixtures.PathFixture;
import mchorse.aperture.camera.modifiers.AngleModifier;
import mchorse.aperture.camera.modifiers.DollyZoomModifier;
import mchorse.aperture.camera.modifiers.DragModifier;
import mchorse.aperture.camera.modifiers.FollowModifier;
import mchorse.aperture.camera.modifiers.LookModifier;
import mchorse.aperture.camera.modifiers.MathModifier;
import mchorse.aperture.camera.modifiers.OrbitModifier;
import mchorse.aperture.camera.modifiers.RemapperModifier;
import mchorse.aperture.camera.modifiers.ShakeModifier;
import mchorse.aperture.camera.modifiers.TranslateModifier;
import mchorse.aperture.capabilities.camera.Camera;
import mchorse.aperture.capabilities.camera.ICamera;
import mchorse.mclib.utils.OpHelper;
import mchorse.blockbuster.fabric.ServerLifecycleEvents;
import mchorse.blockbuster.fabric.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

public class CommonProxy
{
    private static boolean registered;
    private static boolean loaded;

    public static synchronized void preLoad()
    {
        if (registered)
        {
            return;
        }

        registered = true;

        /* Register camera fixtures and modifiers */
        FixtureRegistry.register("idle", IdleFixture.class);
        FixtureRegistry.register("dolly", DollyFixture.class);
        FixtureRegistry.register("circular", CircularFixture.class);
        FixtureRegistry.register("path", PathFixture.class);
        FixtureRegistry.register("keyframe", KeyframeFixture.class);
        FixtureRegistry.register("null", NullFixture.class);
        FixtureRegistry.register("manual", ManualFixture.class);

        ModifierRegistry.register("angle", AngleModifier.class);
        ModifierRegistry.register("translate", TranslateModifier.class);
        ModifierRegistry.register("shake", ShakeModifier.class);
        ModifierRegistry.register("drag", DragModifier.class);
        ModifierRegistry.register("look", LookModifier.class);
        ModifierRegistry.register("follow", FollowModifier.class);
        ModifierRegistry.register("orbit", OrbitModifier.class);
        ModifierRegistry.register("math", MathModifier.class);
        ModifierRegistry.register("remapper", RemapperModifier.class);
        ModifierRegistry.register("dolly_zoom", DollyZoomModifier.class);

        if (FixtureRegistry.NAME_TO_ID.get("manual") != 6)
        {
            throw new IllegalStateException("Aperture fixture registration order is broken: manual != 6");
        }
    }

    public static synchronized void load()
    {
        if (loaded)
        {
            return;
        }

        loaded = true;

        Dispatcher.register();

        CameraUtils.sender = new CameraUtils.ProfileSender()
        {
            @Override
            public void sendProfile(String filename, CameraProfile profile, boolean play, ServerPlayer player)
            {
                Dispatcher.sendTo(new PacketCameraProfile(filename, profile, play), player);
            }

            @Override
            public void sendPlayState(String filename, ServerPlayer player)
            {
                Dispatcher.sendTo(new PacketCameraState(filename, true), player);
            }
        };

        ServerDestination.network = new ServerDestination.NetworkProxy()
        {
            @Override
            public void saveProfile(String filename, CameraProfile profile)
            {
                Dispatcher.sendToServer(new PacketCameraProfile(filename, profile));
            }

            @Override
            public void loadProfile(String filename, boolean force)
            {
                Dispatcher.sendToServer(new PacketLoadCameraProfile(filename, force));
            }

            @Override
            public void renameProfile(String from, String to)
            {
                Dispatcher.sendToServer(new PacketRenameCameraProfile(from, to));
            }

            @Override
            public void removeProfile(String filename)
            {
                Dispatcher.sendToServer(new PacketRemoveCameraProfile(filename));
            }
        };

        ServerLifecycleEvents.SERVER_STARTED.register(server ->
        {
            CameraUtils.serverDirectory = server.getWorldPath(LevelResource.ROOT).toFile();
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server ->
        {
            CameraUtils.serverDirectory = null;
        });

        ServerPlayConnectionEvents.JOIN.register((handler, packetSender, server) ->
        {
            ServerPlayer player = handler.player;
            ICamera camera = Camera.get(player);

            if (camera != null && camera.hasProfile() && OpHelper.isPlayerOp(player))
            {
                CameraUtils.sendProfileToPlayer(camera.currentProfile(), player, false, true);

                camera.setCurrentProfileTimestamp(System.currentTimeMillis());
            }

            Dispatcher.sendTo(new PacketAperture(), player);
        });
    }
}
