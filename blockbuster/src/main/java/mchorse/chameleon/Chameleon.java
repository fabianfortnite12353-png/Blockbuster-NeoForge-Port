package mchorse.chameleon;

import mchorse.chameleon.lib.ChameleonModel;
import mchorse.chameleon.lib.MolangHelper;
import mchorse.chameleon.mclib.ChameleonTree;
import mchorse.chameleon.mclib.ValueButtons;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.events.RegisterConfigEvent;
import mchorse.mclib.math.Variable;
import mchorse.mclib.math.molang.MolangParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Chameleon
{
    /* Sadly "chameleon" mod ID conflicts with another popular mod... */
    public static final String MOD_ID = "chameleon_morph";
    public static final String MODNAME = "Chameleon";
    public static final String VERSION = "1.2.2";

    public static Logger LOGGER = LoggerFactory.getLogger("Chameleon");

    public static final String MORPH_PREFIX = "chameleon.";

    public static final MolangParser PARSER;

    public static final Map<String, ChameleonModel> MODELS = new LinkedHashMap<String, ChameleonModel>();

    public static Runnable modelReloader = () -> {};

    public static ChameleonTree tree;

    public static File modelsFile;

    static
    {
        PARSER = new MolangParser();

        MolangHelper.registerVars(PARSER);

        /* Additional Chameleon specific variables */
        PARSER.register(new Variable("query.head_yaw", 0));
        PARSER.register(new Variable("query.head_pitch", 0));

        PARSER.register(new Variable("query.velocity", 0));
        PARSER.register(new Variable("query.limb_swing", 0));
        PARSER.register(new Variable("query.limb_swing_amount", 0));
        PARSER.register(new Variable("query.age", 0));
    }

    public static void reloadModels()
    {
        modelReloader.run();
    }

    public static Collection<String> getModelKeys()
    {
        return MODELS.isEmpty() ? Collections.emptyList() : MODELS.keySet();
    }

    public static ChameleonModel getModel(String key)
    {
        return MODELS.get(key);
    }

    public static void onConfigRegister(RegisterConfigEvent event)
    {
        ConfigBuilder builder = event.createBuilder("chameleon");

        /* General */
        builder.category("general").register(new ValueButtons("buttons").clientSide());
    }
}
