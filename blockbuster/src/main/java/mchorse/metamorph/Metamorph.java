package mchorse.metamorph;

import java.util.function.BooleanSupplier;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.events.RegisterConfigEvent;
import mchorse.blockbuster.fabric.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Metamorph
{
    /* Metadata fields */
    public static final String MOD_ID = "metamorph";
    public static final String MODNAME = "Metamorph";
    public static final String VERSION = "1.4";

    public static Logger LOGGER = LoggerFactory.getLogger("Metamorph");

    /* OP-access category "metamorph" */
    public static ValueBoolean opEntitySelector = new ValueBoolean("entity_selectors", true);

    /* Category "acquiring" */
    public static ValueBoolean preventGhosts = new ValueBoolean("prevent_ghosts", true);
    public static ValueBoolean preventKillAcquire = new ValueBoolean("prevent_kill_acquire", false);
    public static ValueBoolean acquireImmediately = new ValueBoolean("acquire_immediately", false);

    /* Category "morphs" */
    public static ValueBoolean keepMorphs = new ValueBoolean("keep_morphs", true);
    public static ValueBoolean disablePov = new ValueBoolean("disable_pov", false);
    public static ValueBoolean disableHealth = new ValueBoolean("disable_health", false);
    public static ValueBoolean disableMorphAnimation = new ValueBoolean("disable_morph_animation", false);
    public static ValueBoolean disableMorphDisguise = new ValueBoolean("disable_morph_disguise", false);
    public static ValueBoolean disableFirstPersonHand = new ValueBoolean("disable_first_person_hand", false);
    public static ValueBoolean morphInTightSpaces = new ValueBoolean("morph_in_tight_spaces", false);
    public static ValueBoolean showMorphIdleSounds = new ValueBoolean("show_morph_idle_sounds", true);
    public static ValueBoolean pauseGUIInSP = new ValueBoolean("pause_gui_in_sp", true);
    public static ValueBoolean renderBodyPartAxis = new ValueBoolean("render_bodypart_axis", true);
    public static ValueInt maxRecentMorphs = new ValueInt("max_recent_morphs", 20, 1, 200);
    public static ValueBoolean allowMorphingIntoCategoryMorphs = new ValueBoolean("allow_morphing_into_category_morphs", false);
    public static ValueBoolean loadEntityMorphs = new ValueBoolean("load_entity_morphs", true);

    public static void onConfigRegister(RegisterConfigEvent event)
    {
        opEntitySelector = event.opAccess.category(MOD_ID).getBoolean("entity_selectors", true);
        opEntitySelector.syncable();

        ConfigBuilder builder = event.createBuilder(MOD_ID);

        preventGhosts = builder.category("acquiring").getBoolean("prevent_ghosts", true);
        preventKillAcquire = builder.getBoolean("prevent_kill_acquire", false);
        acquireImmediately = builder.getBoolean("acquire_immediately", false);

        keepMorphs = builder.category("morphs").getBoolean("keep_morphs", true);
        disablePov = builder.getBoolean("disable_pov", false);
        disableHealth = builder.getBoolean("disable_health", false);
        disableMorphAnimation = builder.getBoolean("disable_morph_animation", false);
        disableMorphDisguise = builder.getBoolean("disable_morph_disguise", false);
        disableFirstPersonHand = builder.getBoolean("disable_first_person_hand", false);
        disableFirstPersonHand.clientSide();
        morphInTightSpaces = builder.getBoolean("morph_in_tight_spaces", false);
        showMorphIdleSounds = builder.getBoolean("show_morph_idle_sounds", true);
        pauseGUIInSP = builder.getBoolean("pause_gui_in_sp", true);
        pauseGUIInSP.clientSide();
        renderBodyPartAxis = builder.getBoolean("render_bodypart_axis", true);
        renderBodyPartAxis.clientSide();
        maxRecentMorphs = builder.getInt("max_recent_morphs", 20, 1, 200);
        maxRecentMorphs.clientSide();
        allowMorphingIntoCategoryMorphs = builder.getBoolean("allow_morphing_into_category_morphs", false);
        loadEntityMorphs = builder.getBoolean("load_entity_morphs", true);
        loadEntityMorphs.clientSide();
    }

    public static BooleanSupplier developmentEnvironment =
        () -> FabricLoader.getInstance().isDevelopmentEnvironment();

    public static boolean DEBUG = false;

    public static void log(String message)
    {
        if (DEBUG)
        {
            LOGGER.info(message);
        }
    }
}
