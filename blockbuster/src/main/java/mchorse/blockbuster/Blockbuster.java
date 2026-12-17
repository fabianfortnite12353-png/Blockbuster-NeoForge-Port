package mchorse.blockbuster;

import mchorse.aperture.Aperture;
import mchorse.aperture.commands.CommandAperture;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.aperture.TrackerModifierWiring;
import mchorse.blockbuster.api.ModelHandler;
import mchorse.blockbuster.capabilities.CapabilityHandler;
import mchorse.blockbuster.client.video.ScreenshotConfig;
import mchorse.blockbuster.client.video.VideoConfig;
import mchorse.blockbuster.commands.CommandAction;
import mchorse.blockbuster.commands.CommandDamage;
import mchorse.blockbuster.commands.CommandModelBlock;
import mchorse.blockbuster.commands.CommandMount;
import mchorse.blockbuster.commands.CommandOnHead;
import mchorse.blockbuster.commands.CommandRecord;
import mchorse.blockbuster.commands.CommandScene;
import mchorse.blockbuster.commands.CommandSpectate;
import mchorse.blockbuster.common.BlockbusterPermissions;
import mchorse.blockbuster.common.BlockbusterTab;
import mchorse.blockbuster.common.block.BlockDimGreen;
import mchorse.blockbuster.common.block.BlockDirector;
import mchorse.blockbuster.common.block.BlockGreen;
import mchorse.blockbuster.common.block.BlockModel;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.blockbuster.common.item.BlockbusterItems;
import mchorse.blockbuster.common.item.ItemBlockGreen;
import mchorse.blockbuster.common.item.ItemBlockModel;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.common.tileentity.TileEntityDirector;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.events.PlayerHandler;
import mchorse.blockbuster.events.TickHandler;
import mchorse.blockbuster.legacy.LegacyBlockEntityIds;
import mchorse.blockbuster.network.server.ServerHandlerStructureRequest;
import mchorse.blockbuster.recording.capturing.ActionHandler;
import mchorse.blockbuster.utils.mclib.BlockbusterResourceTransformer;
import mchorse.blockbuster.utils.mclib.ValueAudioButtons;
import mchorse.blockbuster.utils.mclib.ValueMainButtons;
import mchorse.blockbuster_pack.BlockbusterFactory;
import mchorse.blockbuster_pack.MetamorphHandler;
import mchorse.blockbuster_pack.morphs.StructureMorph;
import mchorse.blockbuster_pack.trackers.TrackerRegistry;
import mchorse.chameleon.Chameleon;
import mchorse.chameleon.metamorph.ChameleonFactory;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.utils.keys.LangKey;
import mchorse.mclib.commands.CommandCheats;
import mchorse.mclib.commands.CommandMcLib;
import mchorse.mclib.commands.utils.L10n;
import mchorse.mclib.config.Config;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.config.ConfigManager;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueFloat;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.events.McLibEvents;
import mchorse.mclib.events.RegisterConfigEvent;
import mchorse.mclib.events.RegisterPermissionsEvent;
import mchorse.mclib.network.AbstractDispatcher;
import mchorse.mclib.network.ChannelLedger;
import mchorse.mclib.network.Side;
import mchorse.mclib.network.mclib.Dispatcher;
import mchorse.mclib.network.mclib.common.PacketConfig;
import mchorse.mclib.permissions.DefaultPermissionLevel;
import mchorse.mclib.permissions.PermissionCategory;
import mchorse.mclib.utils.NextTickQueue;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.MetamorphCommon;
import mchorse.metamorph.MetamorphSettingsWiring;
import mchorse.metamorph.api.MorphHandler;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.commands.CommandAcquireMorph;
import mchorse.metamorph.commands.CommandMetamorph;
import mchorse.metamorph.commands.CommandMorph;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import mchorse.blockbuster.fabric.FabricBridge;
import mchorse.blockbuster.fabric.ServerLifecycleEvents;
import mchorse.blockbuster.fabric.ServerTickEvents;
import mchorse.blockbuster.fabric.ServerWorldEvents;
import mchorse.blockbuster.fabric.PacketByteBufs;
import mchorse.blockbuster.fabric.ServerPlayConnectionEvents;
import mchorse.blockbuster.fabric.FabricBlockEntityTypeBuilder;
import mchorse.blockbuster.fabric.FabricDefaultAttributeRegistry;
import mchorse.blockbuster.fabric.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Blockbuster.MOD_ID)
public class Blockbuster
{
    public static final String MOD_ID = "blockbuster";

    public Blockbuster(IEventBus modBus)
    {
        FabricBridge.init(modBus);

        /* Registry content must be created inside RegisterEvent (the first registry
         * event is enough: every vanilla registry is unfrozen for the whole window). */
        modBus.addListener((RegisterEvent event) ->
        {
            if (event.getRegistryKey().equals(Registries.BLOCK))
            {
                registerContent();
            }
        });

        if (mchorse.blockbuster.dev.MixinAudit.enabled())
        {
            modBus.addListener((net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent e) -> e.enqueueWork(mchorse.blockbuster.dev.MixinAudit::run));
        }

        this.onInitialize();

        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            BlockbusterClient.construct(modBus);
        }
    }

    public static final String VERSION = "2.7.2";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ValueFloat recordingCountdown = new ValueFloat("recording_countdown", 1.5F, 0, 10);
    public static ValueInt recordUnloadTime = new ValueInt("record_unload_time", 2400, 600, 72000);
    public static ValueBoolean recordUnload = new ValueBoolean("record_unload", true);
    public static ValueInt recordSyncRate = new ValueInt("record_sync_rate", 6, 1, 30);
    public static ValueBoolean recordAttackOnSwipe = new ValueBoolean("record_attack_on_swipe", true);
    public static ValueBoolean recordCommands = new ValueBoolean("record_commands", true);
    public static ValueString recordChatPrefix = new ValueString("record_chat_prefix", "");
    public static ValueBoolean recordPausePreview = new ValueBoolean("record_pause_preview", true);
    public static ValueBoolean recordRenderDebugPaths = new ValueBoolean("record_render_debug_paths", true);
    public static ValueInt actorTrackingRange = new ValueInt("actor_tracking_range", 256, 64, 1024);
    public static ValueInt actorRenderingRange = new ValueInt("actor_rendering_range", 256, 64, 1024);
    public static ValueBoolean actorAlwaysRender = new ValueBoolean("actor_always_render", false);
    public static ValueBoolean actorAlwaysRenderNames = new ValueBoolean("actor_always_render_names", false);
    public static ValueBoolean actorSwishSwipe = new ValueBoolean("actor_swish_swipe", false);
    public static ValueBoolean actorFixY = new ValueBoolean("actor_y", false);
    public static ValueBoolean actorFallDamage = new ValueBoolean("actor_fall_damage", true);
    public static ValueBoolean actorPlaybackBodyYaw = new ValueBoolean("actor_playback_body_yaw", true);
    public static ValueBoolean damageControl = new ValueBoolean("damage_control", true);
    public static ValueInt damageControlDistance = new ValueInt("damage_control_distance", 64, 1, 1024);
    public static ValueBoolean damageControlMessage = new ValueBoolean("damage_control_message", false);

    public static ValueBoolean debugPlaybackTicks = new ValueBoolean("debug_playback_ticks", false);
    public static ValueBoolean modelBlockResetOnPlayback = new ValueBoolean("reset_on_playback", false);
    public static ValueBoolean modelBlockDisableRendering = new ValueBoolean("model_block_disable_rendering", false);
    public static ValueBoolean modelBlockRenderMissingName = new ValueBoolean("model_block_missing_name_rendering", true);
    public static ValueBoolean modelBlockRenderDebuginf1 = new ValueBoolean("model_block_debug_rendering_f1", false);
    public static ValueBoolean sceneSaveUpdate = new ValueBoolean("save_update", true);

    public static ValueBoolean modelBlockRestore = new ValueBoolean("restore", false);
    public static ValueBoolean immersiveModelBlock = new ValueBoolean("model_block", true);

    public static ValueBoolean modelBlockDisableItemRendering = new ValueBoolean("model_block_disable_item_rendering", false);

    public static ValueInt morphActionOnionSkinColor = new ValueInt("morph_action_color", 0x7FFFFF00).colorAlpha();
    public static ValueInt seqOnionSkinPrev = new ValueInt("seq_prev", 0);
    public static ValueInt seqOnionSkinPrevColor = new ValueInt("seq_prev_color", 0xCCFF0000).colorAlpha();
    public static ValueInt seqOnionSkinNext = new ValueInt("seq_next", 0);
    public static ValueInt seqOnionSkinNextColor = new ValueInt("seq_next_color", 0xCC00FF00).colorAlpha();
    public static ValueInt seqOnionSkinLoopColor = new ValueInt("seq_loop_color", 0xC07F7FFF).colorAlpha();

    public static ValueFloat bbGunSyncDistance = new ValueFloat("bb_gun_sync_distance", 0, 0, 100);

    public static ValueBoolean audioWaveformVisible = new ValueBoolean("waveform_visible", true);
    public static ValueInt audioWaveformDensity = new ValueInt("waveform_density", 20, 10, 100);
    public static ValueFloat audioWaveformWidth = new ValueFloat("waveform_width", 0.5F, 0F, 1F);
    public static ValueInt audioWaveformHeight = new ValueInt("waveform_height", 24, 10, 40);
    public static ValueBoolean audioWaveformFilename = new ValueBoolean("waveform_filename", true);
    public static ValueBoolean audioWaveformTime = new ValueBoolean("waveform_time", true);
    public static ValueBoolean audioSync = new ValueBoolean("audio_sync", true);

    public static ValueBoolean syncedURLTextureDownload = new ValueBoolean("url_skins_sync_download", true);

    public static ValueBoolean watchFiles = new ValueBoolean("watch_files", false);

    public static ValueBoolean addUtilityBlocks = new ValueBoolean("add_utility_blocks", false);

    public static ValueBoolean generalFirstTime = new ValueBoolean("show_first_time_modal", true);

    public static ValueBoolean chromaSky = new ValueBoolean("green_screen_sky", false);
    public static ValueInt chromaSkyColor = new ValueInt("green_screen_sky_color", 0xff00ff00).colorAlpha();

    public static ValueBoolean snowstormDepthSorting = new ValueBoolean("depth_sorting", false);

    /** actor.actor_disable_riding (server): when true the empty-hand click on
     * an actor never mounts it (see {@code EntityActor.interactMob}). */
    public static ValueBoolean actorDisableRiding = new ValueBoolean("actor_disable_riding", false);

    public static ValueString modelFolderPath = new ValueString("path", "");

    public static ValueBoolean immersiveRecordEditor = new ValueBoolean("record_editor", true);

    /* ------------------------------------------------------------------ */
    /* ------------------------------------------------------------------ */

    public static ValueString videoFfmpegPath = new ValueString("ffmpeg_path", VideoConfig.DEFAULT_FFMPEG_PATH);
    public static ValueString videoArguments = new ValueString("arguments", VideoConfig.DEFAULT_ARGUMENTS);
    public static ValueString videoArgumentsAudio = new ValueString("arguments_audio", VideoConfig.DEFAULT_ARGUMENTS_AUDIO);
    public static ValueString videoArgumentsAlpha = new ValueString("arguments_alpha", VideoConfig.DEFAULT_ARGUMENTS_ALPHA);
    public static ValueString videoArgumentsAlphaAudio = new ValueString("arguments_alpha_audio", VideoConfig.DEFAULT_ARGUMENTS_ALPHA_AUDIO);
    public static ValueInt videoWidth = new ValueInt("width", 0, 0, 7680);
    public static ValueInt videoHeight = new ValueInt("height", 0, 0, 7680);
    public static ValueInt videoFrameRate = new ValueInt("frame_rate", VideoConfig.DEFAULT_FRAME_RATE, 1, 240);
    public static ValueInt videoMotionBlur = new ValueInt("motion_blur", VideoConfig.DEFAULT_MOTION_BLUR, 0, 6);
    public static ValueInt videoHeldFrames = new ValueInt("held_frames", VideoConfig.DEFAULT_HELD_FRAMES, 1, 60);
    public static ValueBoolean videoAlpha = new ValueBoolean("alpha", VideoConfig.DEFAULT_ALPHA);
    public static ValueBoolean videoAudio = new ValueBoolean("audio", VideoConfig.DEFAULT_AUDIO);
    public static ValueString videoExportPath = new ValueString("export_path", "");
    public static ValueBoolean videoEncoderLog = new ValueBoolean("encoder_log", VideoConfig.DEFAULT_ENCODER_LOG);

    /* ------------------------------------------------------------------ */
    /* ------------------------------------------------------------------ */

    public static ValueBoolean screenshotTransparent = new ValueBoolean("transparent", ScreenshotConfig.DEFAULT_TRANSPARENT);
    public static ValueBoolean screenshotReplaceVanilla = new ValueBoolean("replace_vanilla", ScreenshotConfig.DEFAULT_REPLACE_VANILLA);
    public static ValueString screenshotExportPath = new ValueString("export_path", ScreenshotConfig.DEFAULT_EXPORT_PATH);

    public static void onConfigRegister(RegisterConfigEvent event)
    {
        ConfigBuilder builder = event.createBuilder(MOD_ID);

        builder.category("general").register(new ValueMainButtons("buttons").clientSide());
        builder.register(generalFirstTime);
        generalFirstTime.clientSide();
        builder.register(debugPlaybackTicks);
        builder.register(chromaSky);
        chromaSky.clientSide();
        builder.register(chromaSkyColor);
        chromaSkyColor.clientSide();
        builder.register(syncedURLTextureDownload);
        syncedURLTextureDownload.clientSide();
        builder.register(addUtilityBlocks);
        addUtilityBlocks.clientSide();
        builder.register(bbGunSyncDistance);
        bbGunSyncDistance.clientSide();
        builder.register(watchFiles);
        watchFiles.clientSide();

        builder.category("model_block").register(modelBlockDisableRendering);
        builder.register(modelBlockDisableItemRendering);
        builder.register(modelBlockRestore);
        builder.register(modelBlockRenderMissingName);
        builder.register(modelBlockRenderDebuginf1);
        builder.getCategory().markClientSide();
        builder.register(modelBlockResetOnPlayback);

        /* Recording category (all server-side). */
        builder.category("recording").register(recordingCountdown);
        builder.register(recordUnloadTime);
        builder.register(recordUnload);
        builder.register(recordSyncRate);
        builder.register(recordAttackOnSwipe);
        builder.register(recordCommands);
        builder.register(recordChatPrefix);
        builder.register(recordPausePreview);
        builder.register(recordRenderDebugPaths);

        /* Scenes category. */
        builder.category("scenes").register(sceneSaveUpdate);

        builder.category("actor").register(actorFallDamage);
        builder.register(actorTrackingRange);
        builder.register(actorRenderingRange);
        actorRenderingRange.clientSide();
        builder.register(actorAlwaysRender);
        actorAlwaysRender.clientSide();
        builder.register(actorAlwaysRenderNames);
        actorAlwaysRenderNames.clientSide();
        builder.register(actorSwishSwipe);
        builder.register(actorFixY);
        actorFixY.clientSide();
        builder.register(actorDisableRiding);
        builder.register(actorPlaybackBodyYaw);
        actorPlaybackBodyYaw.clientSide();

        /* Damage control category (all server-side). */
        builder.category("damage_control").register(damageControl);
        builder.register(damageControlDistance);
        builder.register(damageControlMessage);

        /* Model folder category. */
        builder.category("model_folders").register(modelFolderPath);

        /* Snowstorm category (whole category markClientSide()'d). */
        builder.category("snowstorm").register(snowstormDepthSorting);
        builder.getCategory().markClientSide();

        builder.category("audio").register(new ValueAudioButtons("buttons"));
        builder.register(audioWaveformVisible);
        audioWaveformVisible.clientSide();
        builder.register(audioWaveformDensity);
        audioWaveformDensity.clientSide();
        builder.register(audioWaveformWidth);
        audioWaveformWidth.clientSide();
        builder.register(audioWaveformHeight);
        audioWaveformHeight.clientSide();
        builder.register(audioWaveformFilename);
        audioWaveformFilename.clientSide();
        builder.register(audioWaveformTime);
        audioWaveformTime.clientSide();
        builder.register(audioSync);

        /* Onion skin category (invisible + markClientSide()). Colors use
         * colorAlpha() (baked into the field initializers); seq_prev/seq_next
         * are plain ints. */
        builder.category("onion_skin").register(morphActionOnionSkinColor);
        builder.register(seqOnionSkinPrev);
        builder.register(seqOnionSkinPrevColor);
        builder.register(seqOnionSkinNext);
        builder.register(seqOnionSkinNextColor);
        builder.register(seqOnionSkinLoopColor);
        builder.getCategory().invisible().markClientSide();

        /* Immersive editor category (whole category markClientSide()). */
        builder.category("immersive_editor").register(immersiveModelBlock);
        builder.register(immersiveRecordEditor);
        builder.getCategory().markClientSide();

        CameraHandler.registerConfig(builder);

        builder.category("video").register(videoFfmpegPath);
        builder.register(videoArguments);
        builder.register(videoArgumentsAudio);
        builder.register(videoArgumentsAlpha);
        builder.register(videoArgumentsAlphaAudio);
        builder.register(videoWidth);
        builder.register(videoHeight);
        builder.register(videoFrameRate);
        builder.register(videoMotionBlur);
        builder.register(videoHeldFrames);
        builder.register(videoAlpha);
        builder.register(videoAudio);
        builder.register(videoExportPath);
        builder.register(videoEncoderLog);
        builder.getCategory().markClientSide();

        builder.category("screenshot").register(screenshotTransparent);
        builder.register(screenshotReplaceVanilla);
        builder.register(screenshotExportPath);
        builder.getCategory().markClientSide();
    }

    public static String WIKI_URL()
    {
        return langOrDefault("blockbuster.gui.links.wiki", "https://github.com/mchorse/blockbuster/wiki");
    }

    public static String DISCORD_URL()
    {
        return langOrDefault("blockbuster.gui.links.discord", "https://discord.gg/qfxrqUF");
    }

    public static String CHANNEL_URL()
    {
        return langOrDefault("blockbuster.gui.links.channel", "https://www.youtube.com/c/McHorsesMods");
    }

    public static String TWITTER_URL()
    {
        return langOrDefault("blockbuster.gui.links.twitter", "https://twitter.com/McHorsy");
    }

    public static String TUTORIAL_URL()
    {
        return langOrDefault("blockbuster.gui.links.tutorial", "https://www.youtube.com/watch?v=qDPEjf2TxAc&list=PLLnllO8nnzE-xmqdymsLpxnXTaAbyIVjM&index=2");
    }

    public static String langOrDefault(String lang, String orDefault)
    {
        String result = LangKey.translator.apply(lang, new Object[0]);

        return result.equals(lang) ? orDefault : result;
    }

    public static void onPermissionRegister(RegisterPermissionsEvent event)
    {
        event.registerMod(MOD_ID, DefaultPermissionLevel.OP);

        event.registerCategory(new PermissionCategory("model_block"));
        event.registerPermission(BlockbusterPermissions.editModelBlock = new PermissionCategory("edit"));

        event.endCategory();

        event.registerCategory(new PermissionCategory("scenes"));
        event.registerPermission(BlockbusterPermissions.openScene = new PermissionCategory("open"));

        event.endMod();
    }

    public static final L10n l10n = new L10n(MOD_ID);

    public static void reloadServerModels(boolean force)
    {
        CommonProxy.loadModels(force);
    }

    public static final TickHandler tickHandler = new TickHandler();

    public static EntityType<EntityActor> ACTOR;

    public static BlockModel MODEL_BLOCK;
    public static BlockEntityType<TileEntityModel> MODEL_BLOCK_TILE;

    public static final Item[] modelBlockItems = new Item[16];

    public static SpawnEggItem ACTOR_SPAWN_EGG;

    public static BlockDirector DIRECTOR_BLOCK;
    public static BlockEntityType<TileEntityDirector> DIRECTOR_TILE;

    public static Block greenBlock;
    public static Block dimGreenBlock;

    public static ItemGun GUN;

    public static EntityType<EntityGunProjectile> GUN_PROJECTILE;

    public void onInitialize()
    {
        PlayerHandler.register();

        registerConfigs();

        /* NeoForge: registerContent() runs from RegisterEvent (see constructor). */
        registerNetworking();

        RLUtils.register(new BlockbusterResourceTransformer());

        registerServerEvents();
        registerCommands();

        mchorse.aperture.CommonProxy.load();

        MetamorphCommon.init();

        registerBlockbusterMorphs();

        MetamorphSettingsWiring.install();

        LOGGER.info("Blockbuster (NeoForge 1.21.1 port) initialized");
    }

    private static void registerBlockbusterMorphs()
    {
        if (CommonProxy.models == null)
        {
            CommonProxy.models = new ModelHandler();
        }

        TrackerRegistry.registerDefaults();

        boolean present = MorphManager.INSTANCE.factories.stream()
            .anyMatch(f -> f instanceof BlockbusterFactory);

        if (!present)
        {
            BlockbusterFactory factory = new BlockbusterFactory();

            factory.models = CommonProxy.models;
            MorphManager.INSTANCE.factories.add(factory);
        }

        boolean chameleon = MorphManager.INSTANCE.factories.stream()
            .anyMatch(f -> f instanceof ChameleonFactory);

        if (!chameleon)
        {
            MorphManager.INSTANCE.factories.add(new ChameleonFactory());
        }

        new MetamorphHandler().register();

        if (!morphFactoriesRegistered)
        {
            morphFactoriesRegistered = true;
            MorphManager.INSTANCE.register();
        }
    }

    private static boolean morphFactoriesRegistered = false;

    public static void seedConfigCallbacks()
    {
        ConfigManager.REGISTER_CALLBACKS.add(McLib::onConfigRegister);
        ConfigManager.REGISTER_CALLBACKS.add(Aperture::onConfigRegister);
        ConfigManager.REGISTER_CALLBACKS.add(Metamorph::onConfigRegister);
        ConfigManager.REGISTER_CALLBACKS.add(Chameleon::onConfigRegister);
        ConfigManager.REGISTER_CALLBACKS.add(Blockbuster::onConfigRegister);
    }

    private static void registerConfigs()
    {
        seedConfigCallbacks();

        McLib.proxy.configs.register(
            FabricLoader.getInstance().getConfigDir().toFile());

        McLibEvents.REGISTER_PERMISSIONS.register(Blockbuster::onPermissionRegister);

        RegisterPermissionsEvent permissions = new RegisterPermissionsEvent();

        McLib.onPermissionRegister(permissions);
        McLibEvents.REGISTER_PERMISSIONS.invoker().accept(permissions);
        permissions.loadPermissions();
    }

    private static void registerNetworking()
    {
        Dispatcher.register();

        mchorse.blockbuster.network.Dispatcher.register();

        Config.serverSender = config ->
            Dispatcher.sendToServer(new PacketConfig(config));
        ConfigManager.synchronizer = config ->
            Dispatcher.DISPATCHER.sendToAll(new PacketConfig(config, true));

        ServerLifecycleEvents.SERVER_STARTING.register(AbstractDispatcher::setServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
        {
            AbstractDispatcher.setServer(null);
            NextTickQueue.SERVER.clear();
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
        {
            FriendlyByteBuf buf = PacketByteBufs.create();

            buf.writeUtf(FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown"));

            sender.sendPacket(ChannelLedger.HANDSHAKE, buf);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            AbstractDispatcher.onPlayerDisconnect(handler.getPlayer().getUUID()));

        ServerTickEvents.END_SERVER_TICK.register(server -> NextTickQueue.SERVER.drain());
    }

    public static void onServerStopping()
    {
        CommonProxy.scenes.stopAll();
        CommonProxy.manager.reset();
        CommonProxy.server = null;
    }

    private static void registerServerEvents()
    {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> CommonProxy.server = server);

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> onServerStopping());

        ServerWorldEvents.UNLOAD.register((server, world) -> CommonProxy.scenes.stopAllIn(world));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            CommonProxy.scenes.stopScenesTargeting(handler.getPlayer()));

        ServerTickEvents.END_SERVER_TICK.register(ActionHandler::onServerTick);

        ServerLifecycleEvents.SERVER_STARTED.register(server ->
        {
            ServerHandlerStructureRequest.saveRoot =
                () -> server.getWorldPath(LevelResource.ROOT).toFile();
            StructureMorph.STRUCTURE_CACHE.clear();
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
        {
            ServerHandlerStructureRequest.saveRoot = null;
            StructureMorph.STRUCTURE_CACHE.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> StructureMorph.checkStructures());

        ServerTickEvents.START_WORLD_TICK.register(ActionHandler::onWorldTick);

        ServerTickEvents.START_SERVER_TICK.register(server ->
        {
            TickHandler handler = tickHandler;

            handler.runRunnables(TickHandler.TickType.WORLD, Side.SERVER, TickHandler.Phase.START);
            handler.runRunnables(TickHandler.TickType.PLAYER, Side.SERVER, TickHandler.Phase.START);
        });

        ServerTickEvents.END_SERVER_TICK.register(server ->
        {
            TickHandler handler = tickHandler;

            handler.runRunnables(TickHandler.TickType.WORLD, Side.SERVER, TickHandler.Phase.END);
            handler.runRunnables(TickHandler.TickType.PLAYER, Side.SERVER, TickHandler.Phase.END);
        });

        ActionHandler.register();

        CapabilityHandler.register();

        MorphHandler.register();
    }

    private static void registerCommands()
    {
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent commandEvent) ->
        {
            var dispatcher = commandEvent.getDispatcher();
            var environment = commandEvent.getCommandSelection();

            new CommandAction().register(dispatcher);
            new CommandRecord().register(dispatcher);
            new CommandDamage().register(dispatcher);
            new CommandScene().register(dispatcher);

            new CommandAperture().register(dispatcher);

            new CommandMcLib().register(dispatcher);

            if (environment != Commands.CommandSelection.DEDICATED)
            {
                new CommandCheats().register(dispatcher);
            }

            new CommandMorph().register(dispatcher);
            new CommandAcquireMorph().register(dispatcher);
            new CommandMetamorph().register(dispatcher);

            new CommandOnHead().register(dispatcher);
            new CommandSpectate().register(dispatcher);
            new CommandMount().register(dispatcher);

            new CommandModelBlock().register(dispatcher);
        });
    }

    public static int trackingChunks(int blocks)
    {
        return Math.max(1, Mth.positiveCeilDiv(blocks, 16));
    }

    public static synchronized void registerContent()
    {
        mchorse.aperture.CommonProxy.preLoad();

        TrackerModifierWiring.install();

        BlockbusterItems.register();
        BlockbusterTab.register();

        MetamorphCommon.registerContent();

        if (ACTOR != null)
        {
            return;
        }

        ACTOR = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MOD_ID, "actor"),
            EntityType.Builder.<EntityActor>of((type, world) -> new EntityActor(type, world), MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(trackingChunks(actorTrackingRange.get()))
                .updateInterval(3)
                .build("blockbuster:actor"));

        FabricDefaultAttributeRegistry.register(ACTOR, Mob.createMobAttributes());

        ACTOR_SPAWN_EGG = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, "actor_spawn_egg"),
            new SpawnEggItem(ACTOR, 0xC1AB33, 0xA08D2B, new Item.Properties()));

        registerDirectorBlock();
        registerModelBlock();
        registerBlocks();
    }

    public static void registerDirectorBlock()
    {
        if (DIRECTOR_BLOCK != null)
        {
            return;
        }

        BlockBehaviour.Properties settings = BlockBehaviour.Properties.of()
            .strength(-1.0F, 6000000.0F)
            .noOcclusion();

        DIRECTOR_BLOCK = Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(MOD_ID, "director"),
            new BlockDirector(settings));

        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, "director"),
            new BlockItem(DIRECTOR_BLOCK, new Item.Properties()));

        DIRECTOR_TILE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            LegacyBlockEntityIds.DIRECTOR,
            FabricBlockEntityTypeBuilder
                .create(TileEntityDirector::new, DIRECTOR_BLOCK)
                .build());
    }

    private static void registerModelBlock()
    {
        BlockBehaviour.Properties settings = BlockBehaviour.Properties.of()
            .strength(0.0F, 6000000.0F)
            .lightLevel(state -> state.getValue(BlockModel.LIGHT))
            .noOcclusion()
            .noTerrainParticles();

        MODEL_BLOCK = Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(MOD_ID, "model"),
            new BlockModel(settings));

        modelBlockItems[0] = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, "model"),
            new BlockItem(MODEL_BLOCK, new Item.Properties()));

        for (int i = 1; i < modelBlockItems.length; i++)
        {
            modelBlockItems[i] = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, "model" + i),
                new ItemBlockModel(MODEL_BLOCK, i));
        }

        BlockModel.itemStackProvider =
            light -> new ItemStack(modelBlockItems[light >= 0 && light < modelBlockItems.length ? light : 0]);

        MODEL_BLOCK_TILE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            LegacyBlockEntityIds.MODEL,
            FabricBlockEntityTypeBuilder
                .create(TileEntityModel::new, MODEL_BLOCK)
                .build());
    }

    private static void registerBlocks()
    {
        greenBlock = Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(MOD_ID, "green"),
            new BlockGreen(
                BlockGreen.chromaSettings().lightLevel(state -> 1)));
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, "green"),
            new ItemBlockGreen(greenBlock, new Item.Properties()));

        dimGreenBlock = Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(MOD_ID, "dim_green"),
            new BlockDimGreen(
                BlockGreen.chromaSettings().lightLevel(state -> 0)));
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, "dim_green"),
            new ItemBlockGreen(dimGreenBlock, new Item.Properties()));

        GUN = BlockbusterItems.GUN;

        GUN_PROJECTILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MOD_ID, "projectile"),
            EntityType.Builder.<EntityGunProjectile>of(
                    (type, world) -> new EntityGunProjectile(type, world), MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(trackingChunks(actorTrackingRange.get()))
                .updateInterval(10)
                .build("blockbuster:projectile"));
    }
}
