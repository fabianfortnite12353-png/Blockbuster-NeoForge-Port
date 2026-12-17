package mchorse.metamorph.client.model.custom;

import java.util.HashMap;
import java.util.Map;

import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.metamorph.Metamorph;

public final class CustomModelRegistry
{
    private static final Map<String, Class<? extends ModelCustom>> CLASSES = new HashMap<String, Class<? extends ModelCustom>>();

    static
    {
        register(ModelExtended.class);
        register(ModelBat.class);
        register(ModelBlaze.class);
        register(ModelChicken.class);
        register(ModelGhast.class);
        register(ModelGuardian.class);
        register(ModelIronGolem.class);
        register(ModelSilverfish.class);
        register(ModelSlime.class);
        register(ModelSpider.class);
        register(ModelSquid.class);
    }

    private CustomModelRegistry()
    {}

    private static void register(Class<? extends ModelCustom> clazz)
    {
        CLASSES.put(clazz.getName(), clazz);
    }

    public static Class<? extends ModelCustom> resolve(String name)
    {
        if (name == null || name.isEmpty())
        {
            return null;
        }

        Class<? extends ModelCustom> clazz = CLASSES.get(name);

        if (clazz == null)
        {
            Metamorph.log("Unknown custom model class '" + name + "' - falling back to plain ModelCustom.");
        }

        return clazz;
    }

    public static boolean has(String name)
    {
        return name != null && CLASSES.containsKey(name);
    }
}
