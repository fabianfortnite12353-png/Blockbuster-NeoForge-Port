package mchorse.blockbuster.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class FabricClientBridge
{
    private FabricClientBridge()
    {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void init(IEventBus modBus)
    {
        modBus.addListener((RegisterKeyMappingsEvent e) ->
        {
            for (KeyMapping key : KeyBindingHelper.QUEUE) e.register(key);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
        {
            for (EntityRendererRegistry.Entry entry : EntityRendererRegistry.QUEUE)
            {
                e.registerEntityRenderer((net.minecraft.world.entity.EntityType) entry.type(), (EntityRendererProvider) entry.provider());
            }

            for (BlockEntityRendererRegistry.Entry entry : BlockEntityRendererRegistry.QUEUE)
            {
                e.registerBlockEntityRenderer((net.minecraft.world.level.block.entity.BlockEntityType) entry.type(), (BlockEntityRendererProvider) entry.provider());
            }
        });
        modBus.addListener((RegisterClientReloadListenersEvent e) ->
        {
            for (IdentifiableResourceReloadListener listener : ResourceManagerHelper.CLIENT) e.registerReloadListener(listener);
        });
        modBus.addListener((ModelEvent.RegisterAdditional e) ->
        {
            for (ModelLoadingPlugin plugin : ModelLoadingPlugin.QUEUE)
            {
                plugin.onInitializeModelLoader(models ->
                {
                    for (net.minecraft.resources.ResourceLocation model : models) e.register(ModelResourceLocation.standalone(model));
                });
            }
        });
        modBus.addListener((RegisterClientExtensionsEvent e) ->
        {
            BuiltinItemRendererRegistry.RENDERERS.forEach((item, renderer) -> e.registerItem(new IClientItemExtensions()
            {
                private final BlockEntityWithoutLevelRenderer bewlr = new BlockEntityWithoutLevelRenderer(
                    Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels())
                {
                    @Override
                    public void renderByItem(ItemStack stack, ItemDisplayContext mode, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay)
                    {
                        renderer.render(stack, mode, poseStack, buffers, light, overlay);
                    }
                };

                @Override
                public BlockEntityWithoutLevelRenderer getCustomRenderer()
                {
                    return this.bewlr;
                }
            }, item));
        });

        IEventBus bus = NeoForge.EVENT_BUS;

        bus.addListener((ClientTickEvent.Pre e) -> ClientTickEvents.START_CLIENT_TICK.invoker().onStartTick(Minecraft.getInstance()));
        bus.addListener((ClientTickEvent.Post e) -> ClientTickEvents.END_CLIENT_TICK.invoker().onEndTick(Minecraft.getInstance()));

        bus.addListener((ClientPlayerNetworkEvent.LoggingIn e) ->
            ClientPlayConnectionEvents.JOIN.invoker().onPlayReady(e.getPlayer().connection, (channel, buf) -> ClientPlayNetworking.send(channel, buf), Minecraft.getInstance()));
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) ->
            ClientPlayConnectionEvents.DISCONNECT.invoker().onPlayDisconnect(Minecraft.getInstance().getConnection(), Minecraft.getInstance()));

        bus.addListener((RenderGuiEvent.Post e) ->
            HudRenderCallback.EVENT.invoker().onHudRender(e.getGuiGraphics(), e.getPartialTick().getGameTimeDeltaPartialTick(false)));

        bus.addListener((RenderLevelStageEvent e) ->
        {
            RenderLevelStageEvent.Stage stage = e.getStage();
            Minecraft mc = Minecraft.getInstance();
            WorldRenderContext context = new WorldRenderContext(e.getLevelRenderer(), e.getPoseStack(),
                e.getPartialTick().getGameTimeDeltaPartialTick(false), e.getCamera(), e.getProjectionMatrix(), mc.level,
                mc.renderBuffers().bufferSource());

            if (stage == RenderLevelStageEvent.Stage.AFTER_SKY)
            {
                WorldRenderEvents.START.invoker().onStart(context);
                WorldRenderEvents.AFTER_SETUP.invoker().afterSetup(context);
            }
            else if (stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
            {
                WorldRenderEvents.AFTER_TRANSLUCENT.invoker().afterTranslucent(context);
            }
            else if (stage == RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            {
                WorldRenderEvents.BEFORE_DEBUG_RENDER.invoker().beforeDebugRender(context);
            }
            else if (stage == RenderLevelStageEvent.Stage.AFTER_LEVEL)
            {
                WorldRenderEvents.LAST.invoker().onLast(context);
                WorldRenderEvents.END.invoker().onEnd(context);
            }
        });

        bus.addListener((ScreenEvent.Init.Post e) ->
            ScreenEvents.AFTER_INIT.invoker().afterInit(Minecraft.getInstance(), e.getScreen(), e.getScreen().width, e.getScreen().height));
        bus.addListener((ScreenEvent.Render.Post e) ->
        {
            var event = ScreenEvents.RENDER.get(e.getScreen());

            if (event != null) event.invoker().afterRender(e.getScreen(), e.getGuiGraphics(), e.getMouseX(), e.getMouseY(), e.getPartialTick());
        });
        bus.addListener((ScreenEvent.KeyPressed.Post e) ->
        {
            var event = ScreenKeyboardEvents.KEY.get(e.getScreen());

            if (event != null) event.invoker().afterKeyPress(e.getScreen(), e.getKeyCode(), e.getScanCode(), e.getModifiers());
        });
        bus.addListener((ScreenEvent.MouseScrolled.Post e) ->
        {
            var event = ScreenMouseEvents.SCROLL.get(e.getScreen());

            if (event != null) event.invoker().afterMouseScroll(e.getScreen(), e.getMouseX(), e.getMouseY(), e.getScrollDeltaX(), e.getScrollDeltaY());
        });
    }
}
