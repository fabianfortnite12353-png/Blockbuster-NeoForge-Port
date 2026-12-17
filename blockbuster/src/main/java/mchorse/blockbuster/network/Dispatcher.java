package mchorse.blockbuster.network;

import mchorse.aperture.network.common.PacketCameraProfileList;
import mchorse.blockbuster.aperture.network.common.PacketAudioShift;
import mchorse.blockbuster.aperture.network.common.PacketRequestLength;
import mchorse.blockbuster.aperture.network.common.PacketRequestProfiles;
import mchorse.blockbuster.aperture.network.common.PacketSceneLength;
import mchorse.blockbuster.aperture.network.server.ServerHandlerAudioShift;
import mchorse.blockbuster.aperture.network.server.ServerHandlerRequestLength;
import mchorse.blockbuster.aperture.network.server.ServerHandlerRequestProfiles;
import mchorse.blockbuster.network.common.PacketActorSpawnData;
import mchorse.blockbuster.network.common.PacketCaption;
import mchorse.blockbuster.network.common.PacketDamageControlCheck;
import mchorse.blockbuster.network.common.PacketModifyActor;
import mchorse.blockbuster.network.common.PacketModifyModelBlock;
import mchorse.blockbuster.network.common.PacketOpenGui;
import mchorse.blockbuster.network.common.PacketPlaybackButton;
import mchorse.blockbuster.network.common.PacketReloadModels;
import mchorse.blockbuster.network.common.audio.PacketAudio;
import mchorse.blockbuster.network.common.guns.PacketGunInfo;
import mchorse.blockbuster.network.common.guns.PacketGunInteract;
import mchorse.blockbuster.network.common.guns.PacketGunProjectile;
import mchorse.blockbuster.network.common.guns.PacketGunProjectileSpawnData;
import mchorse.blockbuster.network.common.guns.PacketGunProjectileVanish;
import mchorse.blockbuster.network.common.guns.PacketGunReloading;
import mchorse.blockbuster.network.common.guns.PacketGunShot;
import mchorse.blockbuster.network.common.guns.PacketGunStuck;
import mchorse.blockbuster.network.common.guns.PacketZoomCommand;
import mchorse.blockbuster.network.common.recording.PacketActorPause;
import mchorse.blockbuster.network.common.recording.PacketApplyFrame;
import mchorse.blockbuster.network.common.recording.PacketFramesChunk;
import mchorse.blockbuster.network.common.recording.PacketFramesLoad;
import mchorse.blockbuster.network.common.recording.PacketFramesOverwrite;
import mchorse.blockbuster.network.common.recording.PacketPlayback;
import mchorse.blockbuster.network.common.recording.PacketPlayerRecording;
import mchorse.blockbuster.network.common.recording.PacketRequestFrames;
import mchorse.blockbuster.network.common.recording.PacketRequestRecording;
import mchorse.blockbuster.network.common.recording.PacketRequestedFrames;
import mchorse.blockbuster.network.common.recording.PacketSyncTick;
import mchorse.blockbuster.network.common.recording.PacketUnloadFrames;
import mchorse.blockbuster.network.common.recording.PacketUnloadRecordings;
import mchorse.blockbuster.network.common.recording.PacketUpdatePlayerData;
import mchorse.blockbuster.network.common.recording.actions.PacketActionList;
import mchorse.blockbuster.network.common.recording.actions.PacketActions;
import mchorse.blockbuster.network.common.recording.actions.PacketActionsChange;
import mchorse.blockbuster.network.common.recording.actions.PacketRequestAction;
import mchorse.blockbuster.network.common.recording.actions.PacketRequestActions;
import mchorse.blockbuster.network.common.scene.PacketRequestScenes;
import mchorse.blockbuster.network.common.scene.PacketSceneCast;
import mchorse.blockbuster.network.common.scene.PacketSceneManage;
import mchorse.blockbuster.network.common.scene.PacketScenePause;
import mchorse.blockbuster.network.common.scene.PacketScenePlayback;
import mchorse.blockbuster.network.common.scene.PacketSceneRecord;
import mchorse.blockbuster.network.common.scene.PacketSceneRequestCast;
import mchorse.blockbuster.network.common.scene.PacketScenes;
import mchorse.blockbuster.network.common.scene.sync.PacketSceneGoto;
import mchorse.blockbuster.network.common.scene.sync.PacketScenePlay;
import mchorse.blockbuster.network.common.structure.PacketStructure;
import mchorse.blockbuster.network.common.structure.PacketStructureList;
import mchorse.blockbuster.network.common.structure.PacketStructureListRequest;
import mchorse.blockbuster.network.common.structure.PacketStructureRequest;
import mchorse.blockbuster.network.server.ServerHandlerApplyFrame;
import mchorse.blockbuster.network.server.ServerHandlerDamageControlCheck;
import mchorse.blockbuster.network.server.ServerHandlerModifyActor;
import mchorse.blockbuster.network.server.ServerHandlerModifyModelBlock;
import mchorse.blockbuster.network.server.ServerHandlerPlaybackButton;
import mchorse.blockbuster.network.server.ServerHandlerReloadModels;
import mchorse.blockbuster.network.server.ServerHandlerStructureListRequest;
import mchorse.blockbuster.network.server.ServerHandlerStructureRequest;
import mchorse.blockbuster.network.server.gun.ServerHandlerGunInfo;
import mchorse.blockbuster.network.server.gun.ServerHandlerGunInteract;
import mchorse.blockbuster.network.server.gun.ServerHandlerGunReloading;
import mchorse.blockbuster.network.server.gun.ServerHandlerZoomCommand;
import mchorse.blockbuster.network.server.recording.ServerHandlerFramesChunk;
import mchorse.blockbuster.network.server.recording.ServerHandlerFramesOverwrite;
import mchorse.blockbuster.network.server.recording.ServerHandlerRequestFrames;
import mchorse.blockbuster.network.server.recording.ServerHandlerRequestRecording;
import mchorse.blockbuster.network.server.recording.ServerHandlerUpdatePlayerData;
import mchorse.blockbuster.network.server.recording.actions.ServerHandlerActionsChange;
import mchorse.blockbuster.network.server.recording.actions.ServerHandlerRequestAction;
import mchorse.blockbuster.network.server.recording.actions.ServerHandlerRequestActions;
import mchorse.blockbuster.network.server.scene.ServerHandlerRequestScenes;
import mchorse.blockbuster.network.server.scene.ServerHandlerSceneCast;
import mchorse.blockbuster.network.server.scene.ServerHandlerSceneManage;
import mchorse.blockbuster.network.server.scene.ServerHandlerScenePause;
import mchorse.blockbuster.network.server.scene.ServerHandlerScenePlayback;
import mchorse.blockbuster.network.server.scene.ServerHandlerSceneRecord;
import mchorse.blockbuster.network.server.scene.ServerHandlerSceneRequestCast;
import mchorse.blockbuster.network.server.scene.sync.ServerHandlerSceneGoto;
import mchorse.blockbuster.network.server.scene.sync.ServerHandlerScenePlay;
import mchorse.mclib.network.AbstractDispatcher;
import mchorse.mclib.network.ChannelLedger;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.network.Side;
import mchorse.blockbuster.fabric.PlayerLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class Dispatcher
{
    private static final String CLIENT = "mchorse.blockbuster.network.client.";
    private static final String RECORDING = "mchorse.blockbuster.network.client.recording.";
    private static final String ACTIONS = "mchorse.blockbuster.network.client.recording.actions.";
    private static final String GUNS = "mchorse.blockbuster.network.client.guns.";
    private static final String SCENE = "mchorse.blockbuster.network.client.scene.";

    public static final AbstractDispatcher DISPATCHER = new AbstractDispatcher(ChannelLedger.BLOCKBUSTER)
    {
        @Override
        public void register()
        {
            register(PacketModifyActor.class, CLIENT + "ClientHandlerModifyActor", Side.CLIENT);
            register(PacketModifyActor.class, ServerHandlerModifyActor.class, Side.SERVER);

            register(PacketActorSpawnData.class, CLIENT + "ClientHandlerActorSpawnData", Side.CLIENT);

            register(PacketModifyModelBlock.class, CLIENT + "ClientHandlerModifyModelBlock", Side.CLIENT);
            register(PacketModifyModelBlock.class, ServerHandlerModifyModelBlock.class, Side.SERVER);

            register(PacketOpenGui.class, CLIENT + "ClientHandlerOpenGui", Side.CLIENT);

            register(PacketCaption.class, CLIENT + "ClientHandlerCaption", Side.CLIENT);
            register(PacketPlayerRecording.class, RECORDING + "ClientHandlerPlayerRecording", Side.CLIENT);
            register(PacketSyncTick.class, RECORDING + "ClientHandlerSyncTick", Side.CLIENT);

            register(PacketActorPause.class, RECORDING + "ClientHandlerActorPause", Side.CLIENT);
            register(PacketPlayback.class, RECORDING + "ClientHandlerPlayback", Side.CLIENT);

            register(PacketUnloadFrames.class, RECORDING + "ClientHandlerUnloadFrames", Side.CLIENT);

            register(PacketUnloadRecordings.class, RECORDING + "ClientHandlerUnloadRecordings", Side.CLIENT);

            register(PacketFramesLoad.class, RECORDING + "ClientHandlerFramesLoad", Side.CLIENT);
            register(PacketFramesChunk.class, ServerHandlerFramesChunk.class, Side.SERVER);
            register(PacketRequestedFrames.class, RECORDING + "ClientHandlerRequestedFrames", Side.CLIENT);
            register(PacketRequestFrames.class, ServerHandlerRequestFrames.class, Side.SERVER);
            register(PacketFramesOverwrite.class, ServerHandlerFramesOverwrite.class, Side.SERVER);

            register(PacketApplyFrame.class, RECORDING + "ClientHandlerApplyFrame", Side.CLIENT);
            register(PacketApplyFrame.class, ServerHandlerApplyFrame.class, Side.SERVER);

            register(PacketActionsChange.class, ServerHandlerActionsChange.class, Side.SERVER);
            register(PacketActions.class, ACTIONS + "ClientHandlerActions", Side.CLIENT);
            register(PacketRequestAction.class, ServerHandlerRequestAction.class, Side.SERVER);
            register(PacketRequestActions.class, ServerHandlerRequestActions.class, Side.SERVER);

            register(PacketRequestRecording.class, ServerHandlerRequestRecording.class, Side.SERVER);

            register(PacketActionList.class, ACTIONS + "ClientHandlerActionList", Side.CLIENT);

            register(PacketUpdatePlayerData.class, ServerHandlerUpdatePlayerData.class, Side.SERVER);

            register(PacketSceneCast.class, SCENE + "ClientHandlerSceneCast", Side.CLIENT);
            register(PacketSceneCast.class, ServerHandlerSceneCast.class, Side.SERVER);
            register(PacketSceneRequestCast.class, ServerHandlerSceneRequestCast.class, Side.SERVER);
            register(PacketScenes.class, SCENE + "ClientHandlerScenes", Side.CLIENT);
            register(PacketRequestScenes.class, ServerHandlerRequestScenes.class, Side.SERVER);
            register(PacketSceneManage.class, SCENE + "ClientHandlerSceneManage", Side.CLIENT);
            register(PacketSceneManage.class, ServerHandlerSceneManage.class, Side.SERVER);
            register(PacketSceneGoto.class, ServerHandlerSceneGoto.class, Side.SERVER);
            register(PacketScenePlay.class, ServerHandlerScenePlay.class, Side.SERVER);
            register(PacketScenePlayback.class, ServerHandlerScenePlayback.class, Side.SERVER);
            register(PacketSceneRecord.class, ServerHandlerSceneRecord.class, Side.SERVER);
            register(PacketScenePause.class, ServerHandlerScenePause.class, Side.SERVER);

            register(PacketDamageControlCheck.class, ServerHandlerDamageControlCheck.class, Side.SERVER);

            register(PacketReloadModels.class,
                ServerHandlerReloadModels.class, Side.SERVER);

            register(PacketPlaybackButton.class,
                ServerHandlerPlaybackButton.class, Side.SERVER);
            register(PacketPlaybackButton.class,
                CLIENT + "ClientHandlerPlaybackButton", Side.CLIENT);

            register(PacketGunInfo.class, ServerHandlerGunInfo.class, Side.SERVER);
            register(PacketZoomCommand.class, ServerHandlerZoomCommand.class, Side.SERVER);
            register(PacketGunInfo.class, GUNS + "ClientHandlerGunInfo", Side.CLIENT);
            register(PacketGunShot.class, GUNS + "ClientHandlerGunShot", Side.CLIENT);
            register(PacketGunProjectile.class, GUNS + "ClientHandlerGunProjectile", Side.CLIENT);
            register(PacketGunInteract.class, ServerHandlerGunInteract.class, Side.SERVER);
            register(PacketGunReloading.class, ServerHandlerGunReloading.class, Side.SERVER);
            register(PacketGunInteract.class, GUNS + "ClientHandlerGunInteract", Side.CLIENT);
            register(PacketGunProjectileVanish.class, GUNS + "ClientHandlerGunProjectileVanish", Side.CLIENT);
            register(PacketGunStuck.class, GUNS + "ClientHandlerGunStuck", Side.CLIENT);

            register(PacketGunProjectileSpawnData.class, GUNS + "ClientHandlerGunProjectileSpawnData", Side.CLIENT);

            register(PacketStructure.class, CLIENT + "ClientHandlerStructure", Side.CLIENT);
            register(PacketStructureRequest.class, ServerHandlerStructureRequest.class, Side.SERVER);
            register(PacketStructureList.class, CLIENT + "ClientHandlerStructureList", Side.CLIENT);
            register(PacketStructureListRequest.class, ServerHandlerStructureListRequest.class, Side.SERVER);

            register(PacketAudio.class,
                CLIENT + "audio.ClientHandlerAudio", Side.CLIENT);

            register(PacketRequestProfiles.class,
                ServerHandlerRequestProfiles.class, Side.SERVER);
            register(PacketCameraProfileList.class,
                "mchorse.blockbuster.aperture.network.client.ClientHandlerCameraProfileList", Side.CLIENT);

            register(PacketRequestLength.class,
                ServerHandlerRequestLength.class, Side.SERVER);
            register(PacketSceneLength.class,
                "mchorse.blockbuster.aperture.network.client.ClientHandlerSceneLength", Side.CLIENT);

            register(PacketAudioShift.class,
                ServerHandlerAudioShift.class, Side.SERVER);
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
     * Send message to all players
     */
    public static void sendToAll(IMessage message)
    {
        DISPATCHER.sendToAll(message);
    }

    /**
     * Send message to the server
     */
    public static void sendToServer(IMessage message)
    {
        DISPATCHER.sendToServer(message);
    }

    public static void sendToDimension(IMessage message, ServerLevel world)
    {
        for (ServerPlayer player : PlayerLookup.world(world))
        {
            DISPATCHER.sendTo(message, player);
        }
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
