package mchorse.blockbuster;

import java.util.List;
import mchorse.aperture.client.ApertureClient;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.aperture.CameraHandlerClient;
import mchorse.blockbuster.api.ModelClientHandler;
import mchorse.blockbuster.audio.AudioLibrary;
import mchorse.blockbuster.audio.AudioRenderer;
import mchorse.blockbuster.client.LimbRollWiring;
import mchorse.blockbuster.client.RenderingHandler;
import mchorse.blockbuster.client.SkinHandler;
import mchorse.blockbuster.client.UnsentPacketWiring;
import mchorse.blockbuster.client.commands.ItemNBTCommand;
import mchorse.blockbuster.client.commands.ModelCommands;
import mchorse.blockbuster.client.compat.iris.IrisPbrGifBridge;
import mchorse.blockbuster.client.gui.GuiHandlerClient;
import mchorse.blockbuster.client.gui.GuiRecordingOverlay;
import mchorse.blockbuster.client.gui.dashboard.GuiBlockbusterPanels;
import mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.RecordingEditorRefresh;
import mchorse.blockbuster.client.model.parsing.ModelExtrudedLayer;
import mchorse.blockbuster.client.particles.ParticleLibraryWiring;
import mchorse.blockbuster.client.render.GunMiscRender;
import mchorse.blockbuster.client.render.RenderActor;
import mchorse.blockbuster.client.render.RenderGunProjectile;
import mchorse.blockbuster.client.render.RenderLastPass;
import mchorse.blockbuster.client.render.WorldDebugRenderer;
import mchorse.blockbuster.client.render.item.BlockbusterItemRenderers;
import mchorse.blockbuster.client.render.item.TileEntityGunItemStackRenderer;
import mchorse.blockbuster.client.render.tileentity.ModelBlockRenderWiring;
import mchorse.blockbuster.common.block.BlockGreen;
import mchorse.blockbuster.common.block.ChromaColor;
import mchorse.blockbuster.client.render.tileentity.TileEntityDirectorRenderer;
import mchorse.blockbuster.client.render.tileentity.TileEntityModelItemStackRenderer;
import mchorse.blockbuster.client.render.tileentity.TileEntityModelRenderer;
import mchorse.blockbuster.client.textures.GifTexture;
import mchorse.blockbuster.client.textures.SkinPipelineWiring;
import mchorse.blockbuster.client.textures.Textures;
import mchorse.blockbuster.client.video.ScreenshotKeyHandler;
import mchorse.blockbuster.client.watchdog.SkinWatcherClient;
import mchorse.blockbuster.client.watchdog.TextureReloaderWiring;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.events.PlayerHandler;
import mchorse.blockbuster.events.TickHandler;
import mchorse.blockbuster.network.ClientNetworkState;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.blockbuster.utils.ResourcePackUtils;
import mchorse.blockbuster.utils.mclib.BlockbusterConfigButtons;
import mchorse.blockbuster.utils.mclib.BlockbusterJarTree;
import mchorse.blockbuster.utils.mclib.BlockbusterTree;
import mchorse.blockbuster.utils.mclib.ImageFolder;
import mchorse.blockbuster.utils.mclib.ValueAudioButtons;
import mchorse.blockbuster.utils.mclib.ValueMainButtons;
import mchorse.blockbuster_pack.client.BlockbusterSectionSkins;
import mchorse.blockbuster_pack.client.RecordMorphClient;
import mchorse.blockbuster_pack.client.gui.BlockbusterMorphEditors;
import mchorse.blockbuster_pack.client.render.BlockbusterMorphRenderers;
import mchorse.blockbuster_pack.morphs.structure.StructureRenderers;
import mchorse.blockbuster_pack.trackers.MorphTracker;
import mchorse.chameleon.client.ChameleonClient;
import mchorse.mclib.McLib;
import mchorse.mclib.client.InputRenderer;
import mchorse.mclib.client.KeyboardHandler;
import mchorse.mclib.client.McLibClientSeams;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.keys.LangKey;
import mchorse.mclib.config.Config;
import mchorse.mclib.config.values.Value;
import mchorse.mclib.config.values.ValueGUI;
import mchorse.mclib.network.ChannelLedger;
import mchorse.mclib.network.ClientDispatcherHooks;
import mchorse.mclib.network.Side;
import mchorse.mclib.network.mclib.client.AbstractClientHandlerAnswer;
import mchorse.mclib.network.mclib.client.ConfirmScreenWiring;
import mchorse.mclib.utils.DummyEntity;
import mchorse.mclib.utils.NextTickQueue;
import mchorse.mclib.utils.OpHelper;
import mchorse.mclib.utils.OptifineHelper;
import mchorse.mclib.utils.files.FileTree;
import mchorse.mclib.utils.files.GlobalTree;
import mchorse.metamorph.MetamorphCommon;
import mchorse.metamorph.bodypart.BodyPartRenderer;
import mchorse.metamorph.client.MetamorphClient;
import mchorse.metamorph.client.render.RenderMorph;
import mchorse.metamorph.network.Dispatcher;
import mchorse.vanilla_pack.editors.MetamorphMorphEditors;
import net.neoforged.bus.api.IEventBus;
import mchorse.blockbuster.fabric.FabricClientBridge;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.ClientPlayConnectionEvents;
import mchorse.blockbuster.fabric.ClientPlayNetworking;
import mchorse.blockbuster.fabric.BlockEntityRendererRegistry;
import mchorse.blockbuster.fabric.EntityRendererRegistry;
import mchorse.blockbuster.fabric.HudRenderCallback;
import mchorse.blockbuster.fabric.WorldRenderEvents;
import mchorse.blockbuster.fabric.ResourceManagerHelper;
import mchorse.blockbuster.fabric.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Client-side entrypoint of the Blockbuster mod
 */
public class BlockbusterClient
{
    /** Called from the NeoForge mod constructor on the physical client only. */
    public static void construct(IEventBus modBus)
    {
        FabricClientBridge.init(modBus);

        modBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST,
            (net.neoforged.neoforge.registries.RegisterEvent event) ->
            {
                if (event.getRegistryKey().equals(net.minecraft.core.registries.Registries.ITEM))
                {
                    new BlockbusterClient().onInitializeClient();
                }
            });
    }

    public static KeyboardHandler mclibKeys = new KeyboardHandler();

    public static InputRenderer inputRenderer = new InputRenderer();

    public static mchorse.blockbuster.client.KeyboardHandler keys = new mchorse.blockbuster.client.KeyboardHandler();

    public GunMiscRender gunMiscRender = new GunMiscRender();

    public static ScreenshotKeyHandler screenshotKeys = new ScreenshotKeyHandler();

    public static GuiBlockbusterPanels panels = new GuiBlockbusterPanels();

    public static GuiRecordingOverlay recordingOverlay = new GuiRecordingOverlay();

    public void onInitializeClient()
    {
        Blockbuster.LOGGER.info("Blockbuster (NeoForge 1.21.1 port) client initialized");

        OpHelper.setClientOpLevelProvider(() ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null || mc.player == null)
            {
                return 0;
            }

            return OpHelper.probeOpLevel(mc.player::hasPermissions);
        });

        MorphTracker.shadowPass =
            OptifineHelper::isOptifineShadowPass;

        IrisPbrGifBridge.setup();

        EntityRendererRegistry.register(Blockbuster.ACTOR, RenderActor::new);

        WorldDebugRenderer.install();

        EntityRendererRegistry.register(Blockbuster.GUN_PROJECTILE, RenderGunProjectile::new);

        EntityRendererRegistry.register(MetamorphCommon.MORPH,
            RenderMorph::new);

        this.gunMiscRender.register();

        UnsentPacketWiring.install();

        ItemGun.cacheMigrator =
            TileEntityGunItemStackRenderer::migrate;

        BlockbusterItemRenderers.register();

        GuiModelRenderer.dummyEntityFactory = (mc) ->
            mc == null || mc.level == null ? null : new DummyEntity(EntityType.ARMOR_STAND, mc.level);

        BodyPartRenderer.install();

        BlockEntityRendererRegistry.register(
            Blockbuster.DIRECTOR_TILE, TileEntityDirectorRenderer::new);
        this.registerModelBlockRendering();
        /* Chroma block items: one item model per color, off the BlockStateTag. */
        this.registerChromaItemModels();

        BlockbusterMorphRenderers.register();

        MetamorphClient.init();

        this.registerPlayerTick();

        MetamorphMorphEditors.register();
        BlockbusterMorphEditors.register();

        ChameleonClient.init();

        this.registerNetworking();

        GuiHandlerClient.install();

        ConfirmScreenWiring.install();

        McLibClientSeams.install();

        ParticleLibraryWiring.install();

        CommonProxy.models = new ModelClientHandler();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> onClientJoin());

        this.registerSkins();

        this.registerFileTrees();

        mclibKeys.register();

        inputRenderer.register();

        keys.register();

        screenshotKeys.register();

        panels.register();

        ApertureClient.init();

        CameraHandlerClient.register();

        LimbRollWiring.install();

        ModelCommands.register();

        StructureRenderers.install();

        RecordMorphClient.install();

        RecordingEditorRefresh.install();

        ItemNBTCommand.register();

        Textures.init();

        SkinPipelineWiring.install();

        GuiUtils.installKeyPoller();

        ClientTickEvents.END_CLIENT_TICK.register(client ->
            ModelExtrudedLayer.tickCache());

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
            RenderingHandler.resetEmitters());

        ClientProxy.audio = new AudioLibrary(
            BlockbusterPaths.audio().toFile());

        this.registerAudioLifecycle();

        this.registerAudioOverlay();

        this.registerRecordingOverlay();

        TextureReloaderWiring.install();

        SkinWatcherClient.start();

        registerConfigButtons();

        mchorse.mclib.ClientProxy.init();
    }

    static void onClientJoin()
    {
        CommonProxy.loadModels(false);
        ParticleLibraryWiring.reload();
    }

    public static void registerConfigButtons()
    {
        BlockbusterConfigButtons.register();

        Config module = McLib.proxy.configs.modules.get(Blockbuster.MOD_ID);

        if (module == null)
        {
            return;
        }

        injectButtonsFirst(module, "general", new ValueMainButtons("buttons"));
        injectButtonsFirst(module, "audio", new ValueAudioButtons("buttons"));
    }

    private static void injectButtonsFirst(Config module, String category, ValueGUI buttons)
    {
        Value cat = module.values.get(category);

        if (cat == null)
        {
            cat = new Value(category);
            cat.setConfig(module);
            module.values.put(category, cat);
        }

        if (cat.getSubValue(buttons.id) != null)
        {
            return;
        }

        List<Value> existing = cat.getSubValues();

        cat.removeAllSubValues();
        buttons.clientSide();
        buttons.setConfig(module);
        cat.addSubValue(buttons);

        for (Value value : existing)
        {
            cat.addSubValue(value);
        }
    }

    private void registerChromaItemModels()
    {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, "chroma");

        registerChromaPredicate(Blockbuster.greenBlock, id);
        registerChromaPredicate(Blockbuster.dimGreenBlock, id);
    }

    private static void registerChromaPredicate(Block block, ResourceLocation id)
    {
        if (block == null)
        {
            return;
        }

        Item item = block.asItem();

        if (item == Items.AIR)
        {
            return;
        }

        ItemProperties.register(item, id,
            (stack, world, entity, seed) -> ChromaColor.fromStack(stack).ordinal() / 8F);
    }

    private void registerModelBlockRendering()
    {
        BlockEntityRendererRegistry.register(
            Blockbuster.MODEL_BLOCK_TILE,
            context -> TileEntityModelItemStackRenderer.modelRenderer =
                new TileEntityModelRenderer(context));

        for (int i = 0; i < 16; i++)
        {
            String name = i == 0 ? "model" : "model" + i;
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, name);
            Item item = BuiltInRegistries.ITEM.get(id);

            if (item != Items.AIR)
            {
                BlockbusterItemRenderers.registerModelBlockItem(item);
            }
        }

        ModelBlockRenderWiring.install();

        RenderLastPass.install();
    }

    private void registerAudioLifecycle()
    {
        ClientTickEvents.END_CLIENT_TICK.register(client ->
            RenderingHandler.updateAudioPause(client.isPaused()));

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
            .registerReloadListener(new SimpleSynchronousResourceReloadListener()
            {
                @Override
                public ResourceLocation getFabricId()
                {
                    return ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, "audio_reset");
                }

                @Override
                public void onResourceManagerReload(ResourceManager manager)
                {
                    ClientProxy.onResourceReload();
                }
            });
    }

    private void registerAudioOverlay()
    {
        HudRenderCallback.EVENT.register((context, tickDelta) ->
        {
            if (CameraHandler.isCameraEditorOpen())
            {
                return;
            }

            Minecraft mc = Minecraft.getInstance();

            if (mc == null || mc.getWindow() == null)
            {
                return;
            }

            int w = mc.getWindow().getGuiScaledWidth();
            int h = mc.getWindow().getGuiScaledHeight();
            int width = (int) (w * Blockbuster.audioWaveformWidth.get());

            GuiDraw.bindDrawContext(context);
            AudioRenderer.renderAll((w - width) / 2, h / 2 + h / 4, width, Blockbuster.audioWaveformHeight.get(), w, h);
        });
    }

    private void registerNetworking()
    {
        LangKey.translator = I18n::get;

        ClientDispatcherHooks.install();
        ClientDispatcherHooks.registerClientReceivers(mchorse.mclib.network.mclib.Dispatcher.DISPATCHER);
        ClientDispatcherHooks.registerClientReceivers(mchorse.aperture.network.Dispatcher.DISPATCHER);
        Dispatcher.register();
        ClientDispatcherHooks.registerClientReceivers(Dispatcher.DISPATCHER);
        mchorse.blockbuster.network.Dispatcher.register();
        ClientDispatcherHooks.registerClientReceivers(mchorse.blockbuster.network.Dispatcher.DISPATCHER);

        ClientPlayNetworking.registerGlobalReceiver(ChannelLedger.HANDSHAKE,
            (client, handler, buf, responseSender) -> ClientNetworkState.onHandshake(buf));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientNetworkState.resetHandshake());

        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            NextTickQueue.CLIENT.drain();
            AbstractClientHandlerAnswer.sweep(System.currentTimeMillis());
        });

        ClientTickEvents.START_CLIENT_TICK.register(BlockbusterClient::dispatchTickHandlerStart);
        ClientTickEvents.END_CLIENT_TICK.register(BlockbusterClient::dispatchTickHandlerEnd);

        WorldRenderEvents.START.register(
            context -> mchorse.mclib.events.RenderingHandler.setRendering(true));
        WorldRenderEvents.END.register(
            context -> mchorse.mclib.events.RenderingHandler.setRendering(false));
    }

    static void dispatchTickHandlerStart(Minecraft client)
    {
        Blockbuster.tickHandler.runRunnables(TickHandler.TickType.CLIENT, Side.CLIENT, TickHandler.Phase.START);

        if (client.player != null && !client.isPaused())
        {
            Blockbuster.tickHandler.runRunnables(TickHandler.TickType.PLAYER, Side.CLIENT, TickHandler.Phase.START);
            Blockbuster.tickHandler.runRunnables(TickHandler.TickType.WORLD_CLIENT, Side.CLIENT, TickHandler.Phase.START);
        }
    }

    /** END-phase half of {@link #dispatchTickHandlerStart(Minecraft)}. */
    static void dispatchTickHandlerEnd(Minecraft client)
    {
        Blockbuster.tickHandler.runRunnables(TickHandler.TickType.CLIENT, Side.CLIENT, TickHandler.Phase.END);

        if (client.player != null && !client.isPaused())
        {
            Blockbuster.tickHandler.runRunnables(TickHandler.TickType.PLAYER, Side.CLIENT, TickHandler.Phase.END);
            Blockbuster.tickHandler.runRunnables(TickHandler.TickType.WORLD_CLIENT, Side.CLIENT, TickHandler.Phase.END);
        }
    }

    private void registerSkins()
    {
        BlockbusterPaths.createClientFolders();
        BlockbusterPaths.copyDefaultSkin();
    }

    private void registerPlayerTick()
    {
        PlayerHandler.modelCachePump =
            TileEntityModelItemStackRenderer::tickCache;
        PlayerHandler.gunCachePump =
            TileEntityGunItemStackRenderer::updateClient;
        PlayerHandler.skinsRescan =
            SkinHandler::checkSkinsFolder;
        PlayerHandler.emitterPump =
            RenderingHandler::updateEmitters;
        PlayerHandler.gifPump =
            GifTexture::updateTick;

        ClientTickEvents.START_CLIENT_TICK.register(client ->
            PlayerHandler.INSTANCE.startTick(client.player, client.isPaused()));

        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            PlayerHandler.INSTANCE.endTickClient(client.player, client.isPaused());

            PlayerHandler.INSTANCE.endTickClientOtherPlayers(client.player,
                client.level == null ? null : client.level.players(), client.isPaused());
        });
    }

    private void registerFileTrees()
    {
        ClientProxy.jarTree = new BlockbusterJarTree();
        ClientProxy.tree = new BlockbusterTree(
            new ImageFolder(
                BlockbusterPaths.models().toFile().getPath()));

        GlobalTree.TREE.register(ClientProxy.tree);
        GlobalTree.TREE.register(ClientProxy.jarTree);

        FileTree.addBackEntry(ClientProxy.jarTree.root);

        BlockbusterSectionSkins.install();

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
            .registerReloadListener(new SimpleSynchronousResourceReloadListener()
            {
                @Override
                public ResourceLocation getFabricId()
                {
                    return ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, "jar_tree");
                }

                @Override
                public void onResourceManagerReload(ResourceManager manager)
                {
                    ClientProxy.jarTree.populate(
                        ResourcePackUtils.getAllPictures(manager));
                }
            });
    }

    private void registerRecordingOverlay()
    {
        HudRenderCallback.EVENT.register((context, tickDelta) ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.getWindow() != null)
            {
                recordingOverlay.draw(context, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
        {
            ClientProxy.manager.reset();
            ClientProxy.recordingOverlay.setVisible(false);
        });
    }
}
