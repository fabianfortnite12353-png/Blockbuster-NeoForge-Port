package mchorse.mclib;

import mchorse.mclib.client.gui.utils.ValueColors;
import mchorse.mclib.commands.utils.L10n;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueRL;
import mchorse.mclib.events.RegisterConfigEvent;
import mchorse.mclib.events.RegisterPermissionsEvent;
import mchorse.mclib.permissions.DefaultPermissionLevel;
import mchorse.mclib.permissions.McLibPermissions;
import mchorse.mclib.permissions.PermissionCategory;
import mchorse.mclib.permissions.PermissionFactory;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.PayloadASM;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class McLib
{
    public static final String MOD_ID = "mclib";
    public static final String VERSION = "2.4.3";

    public static final Logger LOGGER = LoggerFactory.getLogger(McLib.MOD_ID);

    public static L10n l10n = new L10n(MOD_ID);

    public static final PermissionFactory permissionFactory = PermissionFactory.INSTANCE;

    public static CommonProxy proxy = new CommonProxy();

    public static ValueBoolean opDropItems = new ValueBoolean("drop_items", true);

    /* Appearance category */
    public static ValueBoolean debugPanel = (ValueBoolean) new ValueBoolean("debug_panel", false).invisible();
    public static ValueColors favoriteColors = new ValueColors("favorite_colors");
    public static ValueInt primaryColor = new ValueInt("primary_color", 0xcc0000).color();
    public static ValueBoolean enableBorders = new ValueBoolean("enable_borders", false);
    public static ValueBoolean enableCheckboxRendering = new ValueBoolean("enable_checkbox_rendering", false);
    public static ValueBoolean enableTrackpadIncrements = new ValueBoolean("enable_trackpad_increments", true);
    public static ValueBoolean enableGridRendering = new ValueBoolean("enable_grid_rendering", true);
    public static ValueInt userIntefaceScale = new ValueInt("user_interface_scale", 2, 0, 4);
    public static ValueInt tooltipStyle = new ValueInt("tooltip_style", 1, 0, 1);
    public static ValueInt trackpadDecimalPlaces = new ValueInt("trackpad_decimal_places", 6, 3, 31);
    public static ValueBoolean renderTranslateTextColors = new ValueBoolean("render_translation_text_colours", false);

    /* Tutorials category */
    public static ValueBoolean enableCursorRendering = new ValueBoolean("enable_mouse_rendering", false);
    public static ValueBoolean enableMouseButtonRendering = new ValueBoolean("enable_mouse_buttons_rendering", false);
    public static ValueBoolean enableKeystrokeRendering = new ValueBoolean("enable_keystrokes_rendering", false);
    public static ValueInt keystrokeOffset = new ValueInt("keystroke_offset", 10, 0, 20);
    public static ValueInt keystrokeMode = new ValueInt("keystroke_position", 1, 0, 4);

    /* Background category */
    public static ValueRL backgroundImage = new ValueRL("image", null);
    public static ValueInt backgroundColor = new ValueInt("color", 0xcc000000).colorAlpha();

    /* Scrollbars category */
    public static ValueBoolean scrollbarFlat = new ValueBoolean("flat", false);
    public static ValueInt scrollbarShadow = new ValueInt("shadow", ColorUtils.HALF_BLACK).colorAlpha();
    public static ValueInt scrollbarWidth = new ValueInt("width", 4, 2, 10);

    /* Multiskin category */
    public static ValueBoolean multiskinMultiThreaded = new ValueBoolean("multithreaded", true);
    public static ValueBoolean multiskinClear = new ValueBoolean("clear", true);

    /* Vanilla category */
    public static ValueInt maxPacketSize = new ValueInt("max_packet_size", PayloadASM.MIN_SIZE, PayloadASM.MIN_SIZE, Integer.MAX_VALUE / 4);

    public static void onConfigRegister(RegisterConfigEvent event)
    {
        event.opAccess.category(MOD_ID).register(opDropItems);

        /* McLib's options */
        ConfigBuilder builder = event.createBuilder(MOD_ID);

        /* Appearance category */
        builder.category("appearance").register(debugPanel);
        builder.register(primaryColor);
        builder.register(enableBorders);
        builder.register(enableCheckboxRendering);
        builder.register(enableTrackpadIncrements);
        builder.register(trackpadDecimalPlaces);
        builder.register(enableGridRendering);
        builder.register(userIntefaceScale);
        tooltipStyle.modes(
            IKey.lang("mclib.tooltip_style.light"),
            IKey.lang("mclib.tooltip_style.dark")
        );
        builder.register(tooltipStyle);
        builder.register(renderTranslateTextColors);

        builder.register(favoriteColors);

        builder.getCategory().markClientSide();

        /* Tutorials category */
        builder.category("tutorials").register(enableCursorRendering);
        builder.register(enableMouseButtonRendering);
        builder.register(enableKeystrokeRendering);
        builder.register(keystrokeOffset);
        keystrokeMode.modes(
            IKey.lang("mclib.keystrokes_position.auto"),
            IKey.lang("mclib.keystrokes_position.bottom_left"),
            IKey.lang("mclib.keystrokes_position.bottom_right"),
            IKey.lang("mclib.keystrokes_position.top_right"),
            IKey.lang("mclib.keystrokes_position.top_left")
        );
        builder.register(keystrokeMode);

        builder.getCategory().markClientSide();

        /* Background category */
        builder.category("background").register(backgroundImage);
        builder.register(backgroundColor);

        builder.getCategory().markClientSide();

        /* Scrollbars category */
        builder.category("scrollbars").register(scrollbarFlat);
        builder.register(scrollbarShadow);
        builder.register(scrollbarWidth);

        builder.getCategory().markClientSide();

        /* Multiskin category */
        builder.category("multiskin").register(multiskinMultiThreaded);
        builder.register(multiskinClear);

        builder.getCategory().markClientSide();

        /* Vanilla category */
        builder.category("vanilla").register(maxPacketSize);
        maxPacketSize.syncable();
    }

    public static void onPermissionRegister(RegisterPermissionsEvent event)
    {
        event.registerMod(MOD_ID, DefaultPermissionLevel.OP);

        event.registerPermission(McLibPermissions.configEdit = new PermissionCategory("edit_config"));

        event.registerCategory(new PermissionCategory("gui"));
        event.registerPermission(McLibPermissions.accessGui = new PermissionCategory("access_gui"));

        event.endMod();
    }
}
