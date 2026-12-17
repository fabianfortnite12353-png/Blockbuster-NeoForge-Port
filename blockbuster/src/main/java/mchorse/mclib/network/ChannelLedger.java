package mchorse.mclib.network;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public final class ChannelLedger
{
    public static final String BLOCKBUSTER = "blockbuster";
    public static final String MCLIB = "mclib";
    public static final String APERTURE = "aperture";
    public static final String METAMORPH = "metamorph";

    public static final ResourceLocation BLOCKBUSTER_CHUNK = bb("chunk");
    public static final ResourceLocation MCLIB_CHUNK = ml("chunk");
    public static final ResourceLocation APERTURE_CHUNK = ap("chunk");
    public static final ResourceLocation METAMORPH_CHUNK = mm("chunk");

    public static final ResourceLocation HANDSHAKE = bb("handshake");

    public static final ResourceLocation MODIFY_ACTOR = bb("modify_actor");
    public static final ResourceLocation ACTOR_PAUSE = bb("actor_pause");
    public static final ResourceLocation ACTOR_SPAWN_DATA = bb("actor_spawn_data");
    public static final ResourceLocation MODIFY_MODEL_BLOCK = bb("modify_model_block");
    public static final ResourceLocation CAPTION = bb("caption");
    public static final ResourceLocation PLAYER_RECORDING = bb("player_recording");
    public static final ResourceLocation SYNC_TICK = bb("sync_tick");
    public static final ResourceLocation PLAYBACK = bb("playback");
    public static final ResourceLocation UNLOAD_FRAMES = bb("unload_frames");
    public static final ResourceLocation UNLOAD_RECORDINGS = bb("unload_recordings");
    public static final ResourceLocation FRAMES_LOAD = bb("frames_load");
    public static final ResourceLocation FRAMES_CHUNK = bb("frames_chunk");
    public static final ResourceLocation REQUESTED_FRAMES = bb("requested_frames");
    public static final ResourceLocation REQUEST_FRAMES = bb("request_frames");
    public static final ResourceLocation FRAMES_OVERWRITE = bb("frames_overwrite");
    public static final ResourceLocation APPLY_FRAME = bb("apply_frame");
    public static final ResourceLocation ACTIONS_CHANGE = bb("actions_change");
    public static final ResourceLocation ACTIONS = bb("actions");
    public static final ResourceLocation REQUEST_ACTION = bb("request_action");
    public static final ResourceLocation REQUEST_ACTIONS = bb("request_actions");
    public static final ResourceLocation REQUEST_RECORDING = bb("request_recording");
    public static final ResourceLocation ACTION_LIST = bb("action_list");
    public static final ResourceLocation SCENE_CAST = bb("scene_cast");
    public static final ResourceLocation SCENE_REQUEST_CAST = bb("scene_request_cast");
    public static final ResourceLocation SCENES = bb("scenes");
    public static final ResourceLocation REQUEST_SCENES = bb("request_scenes");
    public static final ResourceLocation SCENE_MANAGE = bb("scene_manage");
    public static final ResourceLocation UPDATE_PLAYER_DATA = bb("update_player_data");
    public static final ResourceLocation SCENE_GOTO = bb("scene_goto");
    public static final ResourceLocation SCENE_PLAY = bb("scene_play");
    public static final ResourceLocation SCENE_PLAYBACK = bb("scene_playback");
    public static final ResourceLocation SCENE_RECORD = bb("scene_record");
    public static final ResourceLocation SCENE_PAUSE = bb("scene_pause");
    public static final ResourceLocation RELOAD_MODELS = bb("reload_models");
    public static final ResourceLocation GUN_INFO = bb("gun_info");
    public static final ResourceLocation ZOOM_COMMAND = bb("zoom_command");
    public static final ResourceLocation GUN_SHOT = bb("gun_shot");
    public static final ResourceLocation GUN_PROJECTILE = bb("gun_projectile");
    public static final ResourceLocation GUN_INTERACT = bb("gun_interact");
    public static final ResourceLocation GUN_RELOADING = bb("gun_reloading");
    public static final ResourceLocation GUN_PROJECTILE_VANISH = bb("gun_projectile_vanish");
    public static final ResourceLocation GUN_STUCK = bb("gun_stuck");
    public static final ResourceLocation GUN_PROJECTILE_SPAWN_DATA = bb("gun_projectile_spawn_data");
    public static final ResourceLocation STRUCTURE = bb("structure");
    public static final ResourceLocation STRUCTURE_REQUEST = bb("structure_request");
    public static final ResourceLocation STRUCTURE_LIST = bb("structure_list");
    public static final ResourceLocation STRUCTURE_LIST_REQUEST = bb("structure_list_request");
    public static final ResourceLocation PLAYBACK_BUTTON = bb("playback_button");
    public static final ResourceLocation AUDIO = bb("audio");
    public static final ResourceLocation DAMAGE_CONTROL_CHECK = bb("damage_control_check");
    public static final ResourceLocation OPEN_GUI = bb("open_gui");

    public static final ResourceLocation REQUEST_PROFILES = bb("request_profiles");
    public static final ResourceLocation CAMERA_PROFILE_LIST = bb("camera_profile_list");
    public static final ResourceLocation REQUEST_LENGTH = bb("request_length");
    public static final ResourceLocation SCENE_LENGTH = bb("scene_length");
    public static final ResourceLocation AUDIO_SHIFT = bb("audio_shift");

    public static final ResourceLocation MCLIB_DROP_ITEM = ml("drop_item");
    public static final ResourceLocation MCLIB_REQUEST_CONFIGS = ml("request_configs");
    public static final ResourceLocation MCLIB_CONFIG = ml("config");
    public static final ResourceLocation MCLIB_CONFIRM = ml("confirm");
    public static final ResourceLocation MCLIB_ANSWER = ml("answer");
    public static final ResourceLocation MCLIB_BOOLEAN = ml("boolean");
    public static final ResourceLocation MCLIB_REQUEST_PERMISSION = ml("request_permission");

    public static final ResourceLocation APERTURE_APERTURE = ap("aperture");
    public static final ResourceLocation APERTURE_CAMERA_PROFILE = ap("camera_profile");
    public static final ResourceLocation APERTURE_CAMERA_RESET = ap("camera_reset");
    public static final ResourceLocation APERTURE_CAMERA_STATE = ap("camera_state");
    public static final ResourceLocation APERTURE_LOAD_CAMERA_PROFILE = ap("load_camera_profile");
    public static final ResourceLocation APERTURE_REQUEST_CAMERA_PROFILES = ap("request_camera_profiles");
    public static final ResourceLocation APERTURE_CAMERA_PROFILE_LIST = ap("camera_profile_list");
    public static final ResourceLocation APERTURE_RENAME_CAMERA_PROFILE = ap("rename_camera_profile");
    public static final ResourceLocation APERTURE_REMOVE_CAMERA_PROFILE = ap("remove_camera_profile");

    /* metamorph channel (Metamorph 1.4 Dispatcher.register(), slots 0..18) */

    public static final ResourceLocation METAMORPH_ACTION = mm("action");
    public static final ResourceLocation METAMORPH_MORPH = mm("morph");
    public static final ResourceLocation METAMORPH_MORPH_PLAYER = mm("morph_player");
    public static final ResourceLocation METAMORPH_ACQUIRE_MORPH = mm("acquire_morph");
    public static final ResourceLocation METAMORPH_ACQUIRED_MORPHS = mm("acquired_morphs");
    public static final ResourceLocation METAMORPH_SYNC_MORPH = mm("sync_morph");
    public static final ResourceLocation METAMORPH_SELECT_MORPH = mm("select_morph");
    public static final ResourceLocation METAMORPH_CLEAR_ACQUIRED = mm("clear_acquired");
    public static final ResourceLocation METAMORPH_MORPH_STATE = mm("morph_state");
    public static final ResourceLocation METAMORPH_FAVORITE = mm("favorite");
    public static final ResourceLocation METAMORPH_KEYBIND = mm("keybind");
    public static final ResourceLocation METAMORPH_REMOVE_MORPH = mm("remove_morph");
    public static final ResourceLocation METAMORPH_BLACKLIST = mm("blacklist");
    public static final ResourceLocation METAMORPH_SETTINGS = mm("settings");
    public static final ResourceLocation METAMORPH_MORPH_SPAWN_DATA = mm("morph_spawn_data");

    public record Slot(int id, String side)
    {
        @Override
        public String toString()
        {
            return this.id + " " + this.side;
        }
    }

    public record Entry(String packet, List<Slot> slots, ResourceLocation channel, String phase, String note)
    {
    }

    public static final List<Entry> BLOCKBUSTER_CHANNEL;
    public static final List<Entry> MCLIB_CHANNEL;
    public static final List<Entry> APERTURE_CHANNEL;
    public static final List<Entry> METAMORPH_CHANNEL;

    static
    {
        List<Entry> blockbuster = new ArrayList<>();

        blockbuster.add(entry("PacketModifyActor", MODIFY_ACTOR, "", "", s(0, "C"), s(1, "S")));
        blockbuster.add(entry("PacketActorPause", ACTOR_PAUSE, "", "", s(2, "C")));
        blockbuster.add(entry("PacketActorSpawnData", ACTOR_SPAWN_DATA, "", ""));
        blockbuster.add(entry("PacketModifyModelBlock", MODIFY_MODEL_BLOCK, "", "", s(3, "C"), s(4, "S")));
        blockbuster.add(entry("PacketCaption", CAPTION, "", "", s(5, "C")));
        blockbuster.add(entry("PacketPlayerRecording", PLAYER_RECORDING, "", "", s(6, "C")));
        blockbuster.add(entry("PacketSyncTick", SYNC_TICK, "", "", s(7, "C")));
        blockbuster.add(entry("PacketPlayback", PLAYBACK, "", "", s(8, "C"), s(9, "S")));
        blockbuster.add(entry("PacketUnloadFrames", UNLOAD_FRAMES, "", "", s(10, "C")));
        blockbuster.add(entry("PacketUnloadRecordings", UNLOAD_RECORDINGS, "", "", s(11, "C")));
        blockbuster.add(entry("PacketFramesLoad", FRAMES_LOAD, "", "", s(12, "C")));
        blockbuster.add(entry("PacketFramesChunk", FRAMES_CHUNK, "", "", s(13, "S")));
        blockbuster.add(entry("PacketRequestedFrames", REQUESTED_FRAMES, "", "", s(14, "C")));
        blockbuster.add(entry("PacketRequestFrames", REQUEST_FRAMES, "", "", s(15, "S")));
        blockbuster.add(entry("PacketFramesOverwrite", FRAMES_OVERWRITE, "", "", s(16, "S")));
        blockbuster.add(entry("PacketApplyFrame", APPLY_FRAME, "", "", s(17, "C"), s(18, "S")));
        blockbuster.add(entry("PacketActionsChange", ACTIONS_CHANGE, "", "", s(19, "S")));
        blockbuster.add(entry("PacketActions", ACTIONS, "", "", s(20, "C")));
        blockbuster.add(entry("PacketRequestAction", REQUEST_ACTION, "", "", s(21, "S")));
        blockbuster.add(entry("PacketRequestActions", REQUEST_ACTIONS, "", "", s(22, "S")));
        blockbuster.add(entry("PacketRequestRecording", REQUEST_RECORDING, "", "", s(23, "S")));
        blockbuster.add(entry("PacketActionList", ACTION_LIST, "", "", s(24, "C")));
        blockbuster.add(entry("PacketSceneCast", SCENE_CAST, "", "", s(25, "C"), s(26, "S")));
        blockbuster.add(entry("PacketSceneRequestCast", SCENE_REQUEST_CAST, "", "", s(27, "S")));
        blockbuster.add(entry("PacketScenes", SCENES, "", "", s(28, "C")));
        blockbuster.add(entry("PacketRequestScenes", REQUEST_SCENES, "", "", s(29, "S")));
        blockbuster.add(entry("PacketSceneManage", SCENE_MANAGE, "", "",
            s(30, "S (mis-sided client handler)"), s(31, "S")));
        blockbuster.add(entry("PacketUpdatePlayerData", UPDATE_PLAYER_DATA, "", "", s(32, "S")));
        blockbuster.add(entry("PacketSceneGoto", SCENE_GOTO, "", "", s(33, "S")));
        blockbuster.add(entry("PacketScenePlay", SCENE_PLAY, "", "", s(34, "S")));
        blockbuster.add(entry("PacketScenePlayback", SCENE_PLAYBACK, "", "", s(35, "S")));
        blockbuster.add(entry("PacketSceneRecord", SCENE_RECORD, "", "", s(36, "S")));
        blockbuster.add(entry("PacketScenePause", SCENE_PAUSE, "", "", s(37, "S")));
        blockbuster.add(entry("PacketReloadModels", RELOAD_MODELS, "", "", s(38, "S")));
        blockbuster.add(entry("PacketGunInfo", GUN_INFO, "", "",
            s(39, "S"), s(41, "C")));
        blockbuster.add(entry("PacketZoomCommand", ZOOM_COMMAND, "", "", s(40, "S")));
        blockbuster.add(entry("PacketGunShot", GUN_SHOT, "", "", s(42, "C")));
        blockbuster.add(entry("PacketGunProjectile", GUN_PROJECTILE, "", "", s(43, "C")));
        blockbuster.add(entry("PacketGunInteract", GUN_INTERACT, "", "",
            s(44, "S"), s(46, "C")));
        blockbuster.add(entry("PacketGunReloading", GUN_RELOADING, "", "", s(45, "S")));
        blockbuster.add(entry("PacketGunProjectileVanish", GUN_PROJECTILE_VANISH, "", "", s(47, "C")));
        blockbuster.add(entry("PacketGunStuck", GUN_STUCK, "", "", s(48, "C")));
        blockbuster.add(entry("PacketGunProjectileSpawnData", GUN_PROJECTILE_SPAWN_DATA, "", ""));
        blockbuster.add(entry("PacketStructure", STRUCTURE, "", "", s(49, "C")));
        blockbuster.add(entry("PacketStructureRequest", STRUCTURE_REQUEST, "", "", s(50, "S")));
        blockbuster.add(entry("PacketStructureList", STRUCTURE_LIST, "", "", s(51, "C")));
        blockbuster.add(entry("PacketStructureListRequest", STRUCTURE_LIST_REQUEST, "", "", s(52, "S")));
        blockbuster.add(entry("PacketPlaybackButton", PLAYBACK_BUTTON, "", "", s(53, "S"), s(54, "C")));
        blockbuster.add(entry("PacketAudio", AUDIO, "", "", s(55, "C")));
        blockbuster.add(entry("PacketDamageControlCheck", DAMAGE_CONTROL_CHECK, "", "", s(56, "S")));
        blockbuster.add(entry("PacketRequestProfiles", REQUEST_PROFILES, "", "", s(57, "S")));
        blockbuster.add(entry("PacketCameraProfileList", CAMERA_PROFILE_LIST, "", "", s(58, "C")));
        blockbuster.add(entry("PacketRequestLength", REQUEST_LENGTH, "", "", s(59, "S")));
        blockbuster.add(entry("PacketSceneLength", SCENE_LENGTH, "", "", s(60, "C")));
        blockbuster.add(entry("PacketAudioShift", AUDIO_SHIFT, "", "", s(61, "S")));
        blockbuster.add(entry("PacketOpenGui", OPEN_GUI, "", ""));
        blockbuster.add(entry("(handshake)", HANDSHAKE, "", ""));
        blockbuster.add(entry("(chunked transport)", BLOCKBUSTER_CHUNK, "", ""));

        List<Entry> mclib = new ArrayList<>();

        mclib.add(entry("PacketDropItem", MCLIB_DROP_ITEM, "", "", s(0, "S")));
        mclib.add(entry("PacketRequestConfigs", MCLIB_REQUEST_CONFIGS, "", "", s(1, "S")));
        mclib.add(entry("PacketConfig", MCLIB_CONFIG, "", "", s(2, "S"), s(3, "C")));
        mclib.add(entry("PacketConfirm", MCLIB_CONFIRM, "", "", s(4, "C"), s(5, "S")));
        mclib.add(entry("PacketAnswer", MCLIB_ANSWER, "", "", s(6, "C")));
        mclib.add(entry("PacketBoolean", MCLIB_BOOLEAN, "", "", s(7, "C")));
        mclib.add(entry("PacketRequestPermission", MCLIB_REQUEST_PERMISSION, "", "", s(8, "S")));
        mclib.add(entry("(chunked transport)", MCLIB_CHUNK, "", ""));

        List<Entry> aperture = new ArrayList<>();

        aperture.add(entry("PacketAperture", APERTURE_APERTURE, "", "", s(0, "C")));
        aperture.add(entry("PacketCameraProfile", APERTURE_CAMERA_PROFILE, "", "", s(1, "C"), s(2, "S")));
        aperture.add(entry("PacketCameraReset", APERTURE_CAMERA_RESET, "", "",
            s(3, "S")));
        aperture.add(entry("PacketCameraState", APERTURE_CAMERA_STATE, "", "", s(4, "C")));
        aperture.add(entry("PacketLoadCameraProfile", APERTURE_LOAD_CAMERA_PROFILE, "", "", s(5, "S")));
        aperture.add(entry("PacketRequestCameraProfiles", APERTURE_REQUEST_CAMERA_PROFILES, "", "", s(6, "S")));
        aperture.add(entry("PacketCameraProfileList", APERTURE_CAMERA_PROFILE_LIST, "", "", s(7, "C")));
        aperture.add(entry("PacketRenameCameraProfile", APERTURE_RENAME_CAMERA_PROFILE, "", "", s(8, "C"), s(9, "S")));
        aperture.add(entry("PacketRemoveCameraProfile", APERTURE_REMOVE_CAMERA_PROFILE, "", "", s(10, "C"), s(11, "S")));
        aperture.add(entry("(chunked transport)", APERTURE_CHUNK, "", ""));

        List<Entry> metamorph = new ArrayList<>();

        metamorph.add(entry("PacketAction", METAMORPH_ACTION, "", "", s(0, "S")));
        metamorph.add(entry("PacketMorph", METAMORPH_MORPH, "", "", s(1, "C"), s(2, "S")));
        metamorph.add(entry("PacketMorphPlayer", METAMORPH_MORPH_PLAYER, "", "", s(3, "C")));
        metamorph.add(entry("PacketAcquireMorph", METAMORPH_ACQUIRE_MORPH, "", "", s(4, "C"), s(5, "S")));
        metamorph.add(entry("PacketAcquiredMorphs", METAMORPH_ACQUIRED_MORPHS, "", "", s(6, "C")));
        metamorph.add(entry("PacketSyncMorph", METAMORPH_SYNC_MORPH, "", "", s(7, "S")));
        metamorph.add(entry("PacketSelectMorph", METAMORPH_SELECT_MORPH, "", "", s(8, "S")));
        metamorph.add(entry("PacketClearAcquired", METAMORPH_CLEAR_ACQUIRED, "", "", s(9, "S")));
        metamorph.add(entry("PacketMorphState", METAMORPH_MORPH_STATE, "", "", s(10, "C")));
        metamorph.add(entry("PacketFavorite", METAMORPH_FAVORITE, "", "", s(11, "C"), s(12, "S")));
        metamorph.add(entry("PacketKeybind", METAMORPH_KEYBIND, "", "", s(13, "C"), s(14, "S")));
        metamorph.add(entry("PacketRemoveMorph", METAMORPH_REMOVE_MORPH, "", "", s(15, "C"), s(16, "S")));
        metamorph.add(entry("PacketBlacklist", METAMORPH_BLACKLIST, "", "", s(17, "C")));
        metamorph.add(entry("PacketSettings", METAMORPH_SETTINGS, "", "", s(18, "C")));
        metamorph.add(entry("PacketMorphSpawnData", METAMORPH_MORPH_SPAWN_DATA, "", ""));
        metamorph.add(entry("(chunked transport)", METAMORPH_CHUNK, "", ""));

        BLOCKBUSTER_CHANNEL = Collections.unmodifiableList(blockbuster);
        MCLIB_CHANNEL = Collections.unmodifiableList(mclib);
        APERTURE_CHANNEL = Collections.unmodifiableList(aperture);
        METAMORPH_CHANNEL = Collections.unmodifiableList(metamorph);
    }

    private ChannelLedger()
    {}

    private static ResourceLocation bb(String name)
    {
        return ResourceLocation.fromNamespaceAndPath(BLOCKBUSTER, name);
    }

    private static ResourceLocation ml(String name)
    {
        return ResourceLocation.fromNamespaceAndPath(MCLIB, name);
    }

    private static ResourceLocation ap(String name)
    {
        return ResourceLocation.fromNamespaceAndPath(APERTURE, name);
    }

    private static ResourceLocation mm(String name)
    {
        return ResourceLocation.fromNamespaceAndPath(METAMORPH, name);
    }

    private static Slot s(int id, String side)
    {
        return new Slot(id, side);
    }

    private static Entry entry(String packet, ResourceLocation channel, String phase, String note, Slot... slots)
    {
        return new Entry(packet, Arrays.asList(slots), channel, phase, note);
    }
}
