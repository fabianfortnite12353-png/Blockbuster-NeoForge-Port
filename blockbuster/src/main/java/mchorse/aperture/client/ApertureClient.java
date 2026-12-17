package mchorse.aperture.client;

import java.util.Arrays;
import java.util.function.Supplier;
import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraRunner;
import mchorse.aperture.camera.FixtureRegistry;
import mchorse.aperture.camera.ModifierRegistry;
import mchorse.aperture.camera.curves.BrightnessCurve;
import mchorse.aperture.camera.curves.ShaderCenterDepthCurve;
import mchorse.aperture.camera.data.Position;
import mchorse.aperture.camera.data.RenderFrame;
import mchorse.aperture.camera.destination.AbstractDestination;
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
import mchorse.aperture.camera.modifiers.EntityModifier;
import mchorse.aperture.camera.modifiers.FollowModifier;
import mchorse.aperture.camera.modifiers.LookModifier;
import mchorse.aperture.camera.modifiers.MathModifier;
import mchorse.aperture.camera.modifiers.OrbitModifier;
import mchorse.aperture.camera.modifiers.RemapperModifier;
import mchorse.aperture.camera.modifiers.ShakeModifier;
import mchorse.aperture.camera.modifiers.TranslateModifier;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.aperture.client.gui.GuiModifiersManager;
import mchorse.aperture.client.gui.panels.GuiAbstractFixturePanel;
import mchorse.aperture.client.gui.panels.GuiCircularFixturePanel;
import mchorse.aperture.client.gui.panels.GuiDollyFixturePanel;
import mchorse.aperture.client.gui.panels.GuiIdleFixturePanel;
import mchorse.aperture.client.gui.panels.GuiKeyframeFixturePanel;
import mchorse.aperture.client.gui.panels.GuiManualFixturePanel;
import mchorse.aperture.client.gui.panels.GuiNullFixturePanel;
import mchorse.aperture.client.gui.panels.GuiPathFixturePanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiAngleModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiDollyZoomModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiDragModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiFollowModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiLookModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiMathModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiOrbitModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiRemapperModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiShakeModifierPanel;
import mchorse.aperture.client.gui.panels.modifiers.GuiTranslateModifierPanel;
import mchorse.aperture.events.CameraProfileChangedEvent;
import mchorse.aperture.utils.EntitySelector;
import mchorse.aperture.utils.OptifineHelper;
import mchorse.aperture.utils.mclib.ValueShaderOption;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.client.aperture.TrackerModifierClientWiring;
import mchorse.blockbuster.client.compat.iris.ShaderCurveClientWiring;
import mchorse.blockbuster.client.video.MinemaBackend;
import mchorse.blockbuster.client.video.TrackingHooks;
import mchorse.blockbuster.client.video.VideoCaptureWiring;
import mchorse.blockbuster.common.item.ItemPlayback;
import mchorse.blockbuster.recording.scene.SceneLocation;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.config.gui.ConfigGuiProviders;
import mchorse.mclib.utils.Color;
import mchorse.mclib.utils.OpHelper;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import mchorse.blockbuster.fabric.HudRenderCallback;
import mchorse.blockbuster.fabric.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class ApertureClient
{
    public static Supplier<Position> editorPosition = () -> null;

    public static KeyMapping openCameraEditorKey;

    private static boolean initialized;

    public static synchronized void init()
    {
        if (initialized)
        {
            return;
        }

        initialized = true;

        ClientProxy.load();

        Aperture.currentRoll = () -> ClientProxy.control.roll;
        Aperture.currentFov = () ->
        {
            Float override = getFovOverride();

            if (override != null)
            {
                return override;
            }

            Minecraft mc = Minecraft.getInstance();

            return mc == null || mc.options == null ? 70F : mc.options.fov().get().floatValue();
        };

        EntityModifier.clientPlayer = () ->
        {
            Minecraft mc = Minecraft.getInstance();

            return mc == null ? null : mc.player;
        };
        EntityModifier.clientEntityFinder = selector ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null || mc.player == null)
            {
                return null;
            }

            try
            {
                return EntitySelector.matchEntities(mc.player, selector, Entity.class);
            }
            catch (Exception e)
            {
                throw new RuntimeException(e);
            }
        };

        AbstractDestination.clientCameras = ClientProxy::getClientCameras;

        BrightnessCurve.gammaGetter = () ->
        {
            Minecraft mc = Minecraft.getInstance();

            return mc == null || mc.options == null ? 1.0 : mc.options.gamma().get();
        };
        BrightnessCurve.gammaSetter = (value) ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.options != null)
            {
                mc.options.gamma().set(value);
            }
        };

        ShaderCenterDepthCurve.renderDistance = () ->
        {
            Minecraft mc = Minecraft.getInstance();

            return mc == null || mc.options == null ? 12 : mc.options.renderDistance().get();
        };

        ValueShaderOption.shaderLoaded = OptifineHelper::isShaderLoaded;

        registerShaderOptionConfigRow();
        Aperture.applyShaderpackVisibility(OptifineHelper.shaderpackSupported);

        CameraRunner.curveApplier = (profile, progress, partialTick) ->
            ClientProxy.curveManager.applyCurves(profile.curves, progress, partialTick);

        ShaderCurveClientWiring.install();

        ClientProxy.curveManager.refreshCurves();

        MinemaBackend.install();

        VideoCaptureWiring.install();

        TrackingHooks.install();

        CameraHandler.rollGetter = () -> ClientProxy.control.roll;
        CameraHandler.rollSetter = (prevRoll, roll) -> ClientProxy.control.setRoll(prevRoll, roll);

        CameraHandler.rollPartialGetter = (partialTicks) -> ClientProxy.control.getRoll(partialTicks);
        CameraHandler.rollResetter = () -> ClientProxy.control.resetRoll();
        CameraHandler.outsideAttacher = () -> ClientProxy.runner.attachOutside();
        CameraHandler.outsideDetacher = () -> ClientProxy.runner.detachOutside();
        CameraHandler.offsetGetter = () ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.screen instanceof GuiCameraEditor editor)
            {
                return editor.timeline.value;
            }

            return -1;
        };
        CameraHandler.heldPlaybackLocation = () ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null || mc.player == null)
            {
                return null;
            }

            ItemStack right = mc.player.getMainHandItem();

            if (right.getItem() instanceof ItemPlayback)
            {
                net.minecraft.world.item.component.CustomData customData = right.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
                CompoundTag tag = customData == null ? null : customData.copyTag();

                if (tag != null && tag.contains("Scene"))
                {
                    return new SceneLocation(tag.getString("Scene"));
                }
            }

            return null;
        };

        CameraHandler.screenCloser = () ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null)
            {
                return;
            }

            if (mc.screen instanceof GuiCameraEditor editor)
            {
                editor.closeThisScreen();

                return;
            }

            mc.setScreen(null);
        };

        AbstractDestination.serverDestinationCheck = () -> ClientProxy.server && OpHelper.isPlayerOp();

        CameraProfileWiring.install();

        registerClientInfo();

        ClientTickEvents.START_CLIENT_TICK.register(ApertureClient::onClientTickStart);

        RenderFrame.currentRecordingTick = () -> GuiManualFixturePanel.tick;

        RenderFrame.zooming = OptifineHelper::isZooming;

        HudRenderCallback.EVENT.register((context, tickDelta) ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.player != null)
            {
                GuiManualFixturePanel.drawHUD(context, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
            }
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
            ClientProxy.renderer.onLastRender(context));

        HudRenderCallback.EVENT.register((context, tickDelta) ->
            RenderingHandler.drawLetterbox(context));

        CameraProfileChangedEvent.LISTENERS.add(event ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.screen instanceof GuiCameraEditor)
            {
                ((GuiCameraEditor) mc.screen).updateSaveButton(event.profile);
            }
        });

        KeyboardHandler.HANDLER.register();
        openCameraEditorKey = KeyboardHandler.HANDLER.cameraEditor;

        CameraCommands.register();
    }

    private static void registerShaderOptionConfigRow()
    {
        ConfigGuiProviders.register(
            ValueShaderOption.class,
            (mc, gui, value) ->
            {
                GuiToggleElement toggle =
                    new GuiToggleElement(mc, Aperture.optifineShaderOptionCurve, (element) ->
                        ValueShaderOption.reload());

                toggle.flex().reset();

                return Arrays.asList(toggle);
            });
    }

    static void onClientTickStart(Minecraft client)
    {
        if (client == null || client.player == null || client.isPaused())
        {
            return;
        }

        ClientProxy.runner.onPlayerTick();
        ClientProxy.renderer.updateSmooth();
        GuiManualFixturePanel.update();
    }

    private static void registerClientInfo()
    {
        GuiCameraEditor.PANELS.put(IdleFixture.class, GuiIdleFixturePanel.class);
        GuiCameraEditor.PANELS.put(PathFixture.class, GuiPathFixturePanel.class);
        GuiCameraEditor.PANELS.put(CircularFixture.class, GuiCircularFixturePanel.class);
        GuiCameraEditor.PANELS.put(KeyframeFixture.class, GuiKeyframeFixturePanel.class);
        GuiCameraEditor.PANELS.put(NullFixture.class, GuiNullFixturePanel.class);
        GuiCameraEditor.PANELS.put(ManualFixture.class, GuiManualFixturePanel.class);
        GuiCameraEditor.PANELS.put(DollyFixture.class, GuiDollyFixturePanel.class);

        FixtureRegistry.registerClient(IdleFixture.class, "aperture.gui.fixtures.idle", new Color(0.085F, 0.62F, 0.395F));
        FixtureRegistry.registerClient(PathFixture.class, "aperture.gui.fixtures.path", new Color(0.408F, 0.128F, 0.681F));
        FixtureRegistry.registerClient(CircularFixture.class, "aperture.gui.fixtures.circular", new Color(0.298F, 0.631F, 0.247F));
        FixtureRegistry.registerClient(KeyframeFixture.class, "aperture.gui.fixtures.keyframe", new Color(0.874F, 0.184F, 0.625F));
        FixtureRegistry.registerClient(NullFixture.class, "aperture.gui.fixtures.null", new Color(0.1F, 0.1F, 0.12F));
        FixtureRegistry.registerClient(ManualFixture.class, "aperture.gui.fixtures.manual", new Color().set(0x0050b3));
        FixtureRegistry.registerClient(DollyFixture.class, "aperture.gui.fixtures.dolly", new Color().set(0xffa500));

        ModifierRegistry.registerClient(ShakeModifier.class, "aperture.gui.modifiers.shake", new Color(0.085F, 0.62F, 0.395F));
        ModifierRegistry.registerClient(MathModifier.class, "aperture.gui.modifiers.math", new Color(0.408F, 0.128F, 0.681F));
        ModifierRegistry.registerClient(LookModifier.class, "aperture.gui.modifiers.look", new Color(0.1F, 0.5F, 1F));
        ModifierRegistry.registerClient(FollowModifier.class, "aperture.gui.modifiers.follow", new Color(0.85F, 0.137F, 0.329F));
        ModifierRegistry.registerClient(TranslateModifier.class, "aperture.gui.modifiers.translate", new Color(0.298F, 0.631F, 0.247F));
        ModifierRegistry.registerClient(AngleModifier.class, "aperture.gui.modifiers.angle", new Color(0.847F, 0.482F, 0.043F));
        ModifierRegistry.registerClient(OrbitModifier.class, "aperture.gui.modifiers.orbit", new Color(0.874F, 0.184F, 0.625F));
        ModifierRegistry.registerClient(DragModifier.class, "aperture.gui.modifiers.drag", new Color(0.298F, 0.690F, 0.972F));
        ModifierRegistry.registerClient(RemapperModifier.class, "aperture.gui.modifiers.remapper", new Color().set(0x111111));
        ModifierRegistry.registerClient(DollyZoomModifier.class, "aperture.gui.modifiers.dolly_zoom", new Color().set(0x222222));

        GuiModifiersManager.PANELS.put(ShakeModifier.class, GuiShakeModifierPanel.class);
        GuiModifiersManager.PANELS.put(MathModifier.class, GuiMathModifierPanel.class);
        GuiModifiersManager.PANELS.put(LookModifier.class, GuiLookModifierPanel.class);
        GuiModifiersManager.PANELS.put(FollowModifier.class, GuiFollowModifierPanel.class);
        GuiModifiersManager.PANELS.put(TranslateModifier.class, GuiTranslateModifierPanel.class);
        GuiModifiersManager.PANELS.put(AngleModifier.class, GuiAngleModifierPanel.class);
        GuiModifiersManager.PANELS.put(OrbitModifier.class, GuiOrbitModifierPanel.class);
        GuiModifiersManager.PANELS.put(DragModifier.class, GuiDragModifierPanel.class);
        GuiModifiersManager.PANELS.put(RemapperModifier.class, GuiRemapperModifierPanel.class);
        GuiModifiersManager.PANELS.put(DollyZoomModifier.class, GuiDollyZoomModifierPanel.class);

        TrackerModifierClientWiring.install();
    }

    public static Position frame(float tickDelta)
    {
        if (GuiManualFixturePanel.recording)
        {
            Minecraft mc = Minecraft.getInstance();
            GuiAbstractFixturePanel<?> panel = ClientProxy.getCameraEditor().panel.delegate;

            if (mc != null && mc.player != null && panel instanceof GuiManualFixturePanel)
            {
                ((GuiManualFixturePanel) panel).recordFrame(mc.player, tickDelta);
            }
        }

        ClientProxy.runner.outside.onFrame();

        ClientProxy.runner.onRenderTick(tickDelta);

        if (ClientProxy.runner.isRunning())
        {
            return ClientProxy.runner.getPosition();
        }

        Position editor = editorPosition.get();

        if (editor != null)
        {
            return editor;
        }

        /* Smooth camera (writes angles back into the player; the camera
         * then picks them up from the player naturally) */
        ClientProxy.renderer.orientSmooth(tickDelta);

        return null;
    }

    public static boolean isCameraActive()
    {
        return ClientProxy.runner.isRunning() || editorPosition.get() != null;
    }

    public static Float getFovOverride()
    {
        if (ClientProxy.runner.isRunning())
        {
            return ClientProxy.runner.getPosition().angle.fov;
        }

        Position editor = editorPosition.get();

        if (editor != null)
        {
            return editor.angle.fov;
        }

        if (ClientProxy.renderer.smoothFovActive)
        {
            return ClientProxy.renderer.fov.value;
        }

        return null;
    }

    public static float getRoll(float tickDelta)
    {
        return ClientProxy.control.getRoll(tickDelta);
    }

    public static void setSmoothCamera(boolean enabled)
    {
        Minecraft mc = Minecraft.getInstance();

        Aperture.smooth.set(enabled);

        if (enabled && mc != null && mc.player != null)
        {
            ClientProxy.renderer.smooth.set(mc.player.getYRot(), -mc.player.getXRot());
            ClientProxy.renderer.roll.reset(ClientProxy.control.roll);
            ClientProxy.renderer.fov.reset(mc.options.fov().get());
        }
    }
}
