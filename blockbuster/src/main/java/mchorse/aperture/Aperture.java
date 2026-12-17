package mchorse.aperture;

import mchorse.aperture.utils.mclib.ValueShaderOption;
import mchorse.mclib.commands.utils.L10n;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.config.values.Value;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueFloat;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueRL;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.events.RegisterConfigEvent;
import mchorse.mclib.utils.KeyCodes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;

import java.util.function.Supplier;

public class Aperture
{
    /* Mod info */
    public static final String MOD_ID = "aperture";
    public static final String MODNAME = "Aperture";
    public static final String VERSION = "1.8.2";

    /* Mod's logger */
    public static Logger LOGGER = LogManager.getLogger("Aperture");

    public static L10n l10n = new L10n(MOD_ID);

    /* Camera (category "general") */
    public static ValueInt duration = new ValueInt("duration", 30, 1, 1000);
    public static ValueBoolean spectator = new ValueBoolean("spectator", true);
    public static ValueFloat stepFactor = new ValueFloat("step_factor", 0.01F, 0, 10);
    public static ValueFloat rotateFactor = new ValueFloat("rotate_factor", 0.1F, 0, 10);
    public static ValueString commandName = new ValueString("command_name", "camera");
    public static ValueBoolean debugTicks = new ValueBoolean("debug_ticks", false);
    public static ValueBoolean profileRender = new ValueBoolean("profile_render", true);
    public static ValueBoolean profileAutoSave = new ValueBoolean("auto_save", true);
    public static ValueBoolean essentialsTeleport = new ValueBoolean("essentials_tp", false);

    public static ValueBoolean minemaDefaultProfileName = new ValueBoolean("default_profile_name", false);

    public static ValueBoolean optifineShaderOptionCurve = new ValueBoolean("shader_option_curve", true);

    private static Value optifineCategory;

    /* Camera outside mode (category "outside") */
    public static ValueBoolean outside = new ValueBoolean("enabled", false);
    public static ValueBoolean outsideHidePlayer = new ValueBoolean("hide_player", false);
    public static ValueBoolean outsideSky = new ValueBoolean("sky", true);

    /* Server-side op config (category "aperture" of the op-access config) */
    public static ValueBoolean opCameraEditor = new ValueBoolean("camera_editor", true);

    public static ValueBoolean editorSync = new ValueBoolean("sync", false);
    public static ValueBoolean editorLoop = new ValueBoolean("loop", false);
    public static ValueBoolean editorOverlay = new ValueBoolean("overlay", false);
    public static ValueRL editorOverlayRL = new ValueRL("overlay_rl", null);
    public static ValueBoolean editorF1Tooltip = new ValueBoolean("f1_tooltip", true);
    public static ValueBoolean editorDisplayPosition = new ValueBoolean("position", false);
    public static ValueInt editorGuidesColor = new ValueInt("guides_color", 0xcccc0000).colorAlpha();
    public static ValueBoolean editorRuleOfThirds = new ValueBoolean("rule_of_thirds", false);
    public static ValueBoolean editorCenterLines = new ValueBoolean("center_lines", false);
    public static ValueBoolean editorCrosshair = new ValueBoolean("crosshair", false);
    public static ValueBoolean editorLetterbox = new ValueBoolean("letter_box", false);
    public static ValueBoolean editorSeconds = new ValueBoolean("seconds", false);
    public static ValueString editorLetterboxAspect = new ValueString("aspect_ratio", "21:9");
    public static ValueBoolean editorHideChat = new ValueBoolean("hide_chat", true);
    public static ValueInt editorAutoSave = new ValueInt("auto_save", 0, 0, 600);

    /* Flight mode keybinds (category "flight"; LWJGL2 codes, see javadoc) */
    public static ValueInt flightForward = new ValueInt("forward", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_W));
    public static ValueInt flightBackward = new ValueInt("backward", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_S));
    public static ValueInt flightLeft = new ValueInt("left", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_A));
    public static ValueInt flightRight = new ValueInt("right", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_D));
    public static ValueInt flightUp = new ValueInt("up", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_SPACE));
    public static ValueInt flightDown = new ValueInt("down", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_LEFT_SHIFT));
    public static ValueInt flightCameraUp = new ValueInt("camera_up", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_UP));
    public static ValueInt flightCameraDown = new ValueInt("camera_down", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_DOWN));
    public static ValueInt flightCameraLeft = new ValueInt("camera_left", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_LEFT));
    public static ValueInt flightCameraRight = new ValueInt("camera_right", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_RIGHT));
    public static ValueInt flightCameraFovMinus = new ValueInt("fov_minus", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_LEFT_BRACKET));
    public static ValueInt flightCameraFovPlus = new ValueInt("fov_plus", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_RIGHT_BRACKET));
    public static ValueInt flightCameraRollMinus = new ValueInt("roll_minus", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_APOSTROPHE));
    public static ValueInt flightCameraRollPlus = new ValueInt("roll_plus", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_BACKSLASH));
    public static ValueInt flightCameraSpeedMinus = new ValueInt("speed_minus", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_O));
    public static ValueInt flightCameraSpeedPlus = new ValueInt("speed_plus", KeyCodes.glfwToLwjgl2(GLFW.GLFW_KEY_P));

    /* Smooth camera (category "smooth") */
    public static ValueBoolean smooth = new ValueBoolean("enabled", false);
    public static ValueBoolean smoothClampPitch = new ValueBoolean("clamp", true);
    public static ValueFloat smoothFricX = new ValueFloat("x_friction", 0.92F, 0.0F, 1.0F);
    public static ValueFloat smoothFricY = new ValueFloat("y_friction", 0.92F, 0.0F, 1.0F);
    public static ValueFloat rollFriction = new ValueFloat("roll_friction", 0.985F, 0.0F, 0.99999F);
    public static ValueFloat rollFactor = new ValueFloat("roll_speed", 0.01F, 0.0F, 10.0F);
    public static ValueFloat fovFriction = new ValueFloat("fov_friction", 0.985F, 0.0F, 0.99999F);
    public static ValueFloat fovFactor = new ValueFloat("fov_speed", 0.075F, 0.0F, 10.0F);

    public static Supplier<Float> currentRoll = () -> 0F;

    public static Supplier<Float> currentFov = () -> 70F;

    public static void onConfigRegister(RegisterConfigEvent event)
    {
        /* Op-access: syncable camera_editor toggle (drives canUseCameraEditor) */
        event.opAccess.category(MOD_ID).register(opCameraEditor);
        opCameraEditor.syncable();

        ConfigBuilder builder = event.createBuilder(MOD_ID);

        /* Camera (general) */
        builder.category("general").register(duration);
        builder.register(spectator);
        builder.register(stepFactor);
        builder.register(rotateFactor);
        builder.register(commandName);
        builder.register(debugTicks);
        builder.register(profileRender);
        builder.register(profileAutoSave);
        builder.register(essentialsTeleport);

        if (sanitizeCommandName(commandName.get()).isEmpty())
        {
            commandName.set("camera");
        }

        builder.getCategory().markClientSide();

        /* Camera outside mode */
        builder.category("outside").register(outside);
        builder.register(outsideHidePlayer);
        builder.register(outsideSky);

        builder.getCategory().markClientSide();

        builder.category("editor").register(editorSync);
        builder.register(editorLoop);
        builder.register(editorOverlay);
        builder.register(editorOverlayRL);
        builder.register(editorF1Tooltip);
        builder.register(editorDisplayPosition);
        builder.register(editorGuidesColor);
        builder.register(editorRuleOfThirds);
        builder.register(editorCenterLines);
        builder.register(editorCrosshair);
        builder.register(editorLetterbox);
        builder.register(editorLetterboxAspect);
        builder.register(editorHideChat);
        builder.register(editorSeconds);
        builder.register(editorAutoSave);

        builder.getCategory().markClientSide();

        /* Flight mode keybinds (config ints, marked as keybind subtype) */
        builder.category("flight").register(flightForward.keybind());
        builder.register(flightBackward.keybind());
        builder.register(flightLeft.keybind());
        builder.register(flightRight.keybind());
        builder.register(flightUp.keybind());
        builder.register(flightDown.keybind());
        builder.register(flightCameraUp.keybind());
        builder.register(flightCameraDown.keybind());
        builder.register(flightCameraLeft.keybind());
        builder.register(flightCameraRight.keybind());
        builder.register(flightCameraFovMinus.keybind());
        builder.register(flightCameraFovPlus.keybind());
        builder.register(flightCameraRollMinus.keybind());
        builder.register(flightCameraRollPlus.keybind());
        builder.register(flightCameraSpeedMinus.keybind());
        builder.register(flightCameraSpeedPlus.keybind());

        builder.getCategory().markClientSide();

        /* Smooth camera */
        builder.category("smooth").register(smooth);
        builder.register(smoothClampPitch);
        builder.register(smoothFricX);
        builder.register(smoothFricY);
        builder.register(rollFriction);
        builder.register(rollFactor);
        builder.register(fovFriction);
        builder.register(fovFactor);

        builder.getCategory().markClientSide();

        builder.category("minema").register(minemaDefaultProfileName);

        builder.getCategory().markClientSide();

        builder.category("optifine").register(optifineShaderOptionCurve);
        optifineShaderOptionCurve.invisible();
        builder.register(new ValueShaderOption("option").clientSide());

        optifineCategory = builder.getCategory();
        optifineCategory.markClientSide();
    }

    public static void applyShaderpackVisibility(boolean shaderpackSupported)
    {
        if (!shaderpackSupported && optifineCategory != null)
        {
            optifineCategory.invisible();
        }
    }

    public static String sanitizeCommandName(String name)
    {
        return name.trim().replaceAll("[^\\w\\d_\\-]+", "");
    }

    public static String cameraCommandName()
    {
        String sanitized = sanitizeCommandName(commandName.get());

        return sanitized.isEmpty() ? "camera" : sanitized;
    }
}
