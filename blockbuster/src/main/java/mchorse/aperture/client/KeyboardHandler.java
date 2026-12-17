package mchorse.aperture.client;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraControl;
import mchorse.mclib.utils.OpHelper;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import mchorse.blockbuster.fabric.ClientPlayConnectionEvents;
import mchorse.blockbuster.fabric.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class KeyboardHandler
{
    private static final int NONE = GLFW.GLFW_KEY_UNKNOWN;

    public static final KeyboardHandler HANDLER = new KeyboardHandler();

    /** Whether the client is currently inside a ReplayMod replay world. */
    public static boolean inReplay;

    /* Camera profile keys */
    private KeyMapping toggleRender;
    private KeyMapping toggleRunning;
    private KeyMapping addPoint;

    /* Roll and FOV */
    public KeyMapping addRoll;
    public KeyMapping reduceRoll;
    private KeyMapping resetRoll;

    public KeyMapping addFov;
    public KeyMapping reduceFov;
    private KeyMapping resetFov;

    /* Camera control */
    private KeyMapping stepUp;
    private KeyMapping stepDown;
    private KeyMapping stepLeft;
    private KeyMapping stepRight;
    private KeyMapping stepFront;
    private KeyMapping stepBack;

    private KeyMapping rotateUp;
    private KeyMapping rotateDown;
    private KeyMapping rotateLeft;
    private KeyMapping rotateRight;

    /* Misc. */
    public KeyMapping cameraEditor;
    private KeyMapping smoothCamera;

    /** Float accumulator backing the int FOV option (see class doc). */
    private float fovAccumulator;

    private boolean registered;

    public void register()
    {
        if (this.registered)
        {
            return;
        }

        this.registered = true;

        this.createBindings();

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> onUserLogIn(isReplayModLoaded()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onUserLogOut(isReplayModLoaded()));
    }

    static boolean isReplayModLoaded()
    {
        return FabricLoader.getInstance().isModLoaded("replaymod");
    }

    static void onUserLogIn(boolean replayModLoaded)
    {
        if (replayModLoaded)
        {
            inReplay = checkReplayWorld();
        }
    }

    static void onUserLogOut(boolean replayModLoaded)
    {
        ClientProxy.control.reset();
        ClientProxy.cameraEditor = null;
        ClientProxy.server = false;

        if (replayModLoaded)
        {
            inReplay = false;
        }
    }

    protected void createBindings()
    {
        String camera = "key.aperture.camera";
        String profile = "key.aperture.profile.title";
        String control = "key.aperture.control.title";
        String misc = "key.aperture.misc";

        /* Camera profile keys */
        this.toggleRender = this.create("key.aperture.profile.toggle", GLFW.GLFW_KEY_P, profile);
        this.toggleRunning = this.create("key.aperture.profile.playback", GLFW.GLFW_KEY_Z, profile);
        this.addPoint = this.create("key.aperture.profile.point", NONE, profile);

        /* Roll and FOV */
        this.addRoll = this.create("key.aperture.roll.add", NONE, camera);
        this.reduceRoll = this.create("key.aperture.roll.reduce", NONE, camera);
        this.resetRoll = this.create("key.aperture.roll.reset", NONE, camera);

        this.addFov = this.create("key.aperture.fov.add", NONE, camera);
        this.reduceFov = this.create("key.aperture.fov.reduce", NONE, camera);
        this.resetFov = this.create("key.aperture.fov.reset", NONE, camera);

        /* Camera control */
        this.stepUp = this.create("key.aperture.control.stepUp", NONE, control);
        this.stepDown = this.create("key.aperture.control.stepDown", NONE, control);
        this.stepLeft = this.create("key.aperture.control.stepLeft", NONE, control);
        this.stepRight = this.create("key.aperture.control.stepRight", NONE, control);
        this.stepFront = this.create("key.aperture.control.stepFront", NONE, control);
        this.stepBack = this.create("key.aperture.control.stepBack", NONE, control);

        this.rotateUp = this.create("key.aperture.control.rotateUp", NONE, control);
        this.rotateDown = this.create("key.aperture.control.rotateDown", NONE, control);
        this.rotateLeft = this.create("key.aperture.control.rotateLeft", NONE, control);
        this.rotateRight = this.create("key.aperture.control.rotateRight", NONE, control);

        /* Misc */
        this.cameraEditor = this.create("key.aperture.camera_editor", GLFW.GLFW_KEY_C, misc);
        this.smoothCamera = this.create("key.aperture.smooth_camera", NONE, misc);
    }

    private KeyMapping create(String translation, int code, String category)
    {
        return this.registerBinding(new KeyMapping(translation, InputConstants.Type.KEYSYM, code, category));
    }

    protected KeyMapping registerBinding(KeyMapping binding)
    {
        return KeyBindingHelper.registerKeyBinding(binding);
    }

    static final String REPLAY_MOD_REPLAY = "com.replaymod.replay.ReplayModReplay";

    public static boolean checkReplayWorld()
    {
        return checkReplayWorld(REPLAY_MOD_REPLAY);
    }

    static boolean checkReplayWorld(String className)
    {
        try
        {
            Class<?> replayMod = Class.forName(className);
            Field replayField = replayMod.getField("instance");
            Object instance = replayField.get(null);

            try
            {
                Field replayHandlerField = replayMod.getDeclaredField("replayHandler");

                replayHandlerField.setAccessible(true);

                return replayHandlerField.get(instance) != null;
            }
            catch (Exception e)
            {
                /* fall through to the fallback chain */
            }

            /* Fallback 1: the public getter (the more stable API surface) */
            try
            {
                Method getter = replayMod.getMethod("getReplayHandler");

                getter.setAccessible(true);

                return getter.invoke(instance) != null;
            }
            catch (Exception e)
            {
                /* fall through */
            }

            /* Fallback 2: any instance field typed *ReplayHandler */
            for (Field field : replayMod.getDeclaredFields())
            {
                if (!Modifier.isStatic(field.getModifiers()) && field.getType().getName().endsWith("ReplayHandler"))
                {
                    field.setAccessible(true);

                    return field.get(instance) != null;
                }
            }
        }
        catch (Exception e)
        {
        }
        catch (LinkageError e)
        {
        }

        return false;
    }

    private void onClientTick(Minecraft mc)
    {
        this.dispatchTick(mc, mc.player);
    }

    void dispatchTick(Minecraft mc, LocalPlayer player)
    {
        if (player == null || inReplay)
        {
            return;
        }

        this.handleEdge(mc, player);

        if (!this.screenOpen(mc))
        {
            this.handleHeld(player);
        }
    }

    protected boolean screenOpen(Minecraft mc)
    {
        return mc.screen != null;
    }

    protected void handleEdge(Minecraft mc, LocalPlayer player)
    {
        CameraControl control = ClientProxy.control;

        while (this.toggleRender.consumeClick())
        {
            this.toggleProfileRender();
        }

        while (this.toggleRunning.consumeClick())
        {
            if (ClientProxy.canUseCameraEditor())
            {
                ClientProxy.runner.toggle(ClientProxy.control.currentProfile, 0);
            }
        }

        while (this.resetRoll.consumeClick())
        {
            control.resetRoll();
        }

        while (this.resetFov.consumeClick())
        {
            control.resetFOV();
        }

        while (this.cameraEditor.consumeClick())
        {
            if (mc.screen == null && mc.level != null && ClientProxy.canUseCameraEditor())
            {
                ClientProxy.openCameraEditor();
            }
        }

        while (this.addPoint.consumeClick())
        {
            if (ClientProxy.canUseCameraEditor())
            {
                ClientProxy.getCameraEditor().addPathPoint();
            }
        }

        while (this.smoothCamera.consumeClick())
        {
            ApertureClient.setSmoothCamera(!ClientProxy.renderer.smooth.enabled.get());
        }
    }

    private void toggleProfileRender()
    {
        Aperture.profileRender.set(!Aperture.profileRender.get());

        if (Aperture.profileRender.getConfig() != null)
        {
            Aperture.profileRender.getConfig().save();
        }
    }

    protected void handleHeld(LocalPlayer player)
    {
        Minecraft mc = Minecraft.getInstance();

        if (!ClientProxy.renderer.smooth.enabled.get())
        {
            CameraControl control = ClientProxy.control;

            /* Roll ramp */
            if (this.addRoll.isDown())
            {
                control.roll += 0.5F;
            }
            else if (this.reduceRoll.isDown())
            {
                control.roll -= 0.5F;
            }

            if (mc.options != null)
            {
                if (this.addFov.isDown() || this.reduceFov.isDown())
                {
                    this.fovAccumulator += this.addFov.isDown() ? 0.25F : -0.25F;
                    mc.options.fov().set(Math.round(this.fovAccumulator));
                }
                else
                {
                    this.fovAccumulator = mc.options.fov().get();
                }
            }
        }

        double factor = Aperture.stepFactor.get();
        double angleFactor = Aperture.rotateFactor.get();

        float yaw = player.getYRot();
        float pitch = player.getXRot();

        if (this.rotateUp.isDown() || this.rotateDown.isDown())
        {
            pitch += (this.rotateUp.isDown() ? -angleFactor : angleFactor);
        }

        if (this.rotateLeft.isDown() || this.rotateRight.isDown())
        {
            yaw += (this.rotateLeft.isDown() ? -angleFactor : angleFactor);
        }

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        double xx = 0;
        double yy = 0;
        double zz = 0;

        if (this.stepUp.isDown() || this.stepDown.isDown())
        {
            yy = (this.stepUp.isDown() ? factor : -factor);
        }

        if (this.stepLeft.isDown() || this.stepRight.isDown())
        {
            xx = (this.stepLeft.isDown() ? factor : -factor);
        }

        if (this.stepFront.isDown() || this.stepBack.isDown())
        {
            zz = (this.stepFront.isDown() ? factor : -factor);
        }

        if (!OpHelper.isPlayerOp())
        {
            return;
        }

        if (xx != 0 || yy != 0 || zz != 0 || yaw != player.getYRot() || pitch != player.getXRot())
        {
            Vec3 vec = new Vec3(xx, yy, zz);

            vec = vec.yRot(-yaw / 180F * (float) Math.PI);

            x += vec.x;
            y += vec.y;
            z += vec.z;

            player.moveTo(x, y, z, yaw, pitch);
            player.setDeltaMovement(0, 0, 0);
        }
    }
}
