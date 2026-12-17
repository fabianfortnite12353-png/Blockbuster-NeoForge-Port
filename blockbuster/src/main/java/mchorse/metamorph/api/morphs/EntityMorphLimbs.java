package mchorse.metamorph.api.morphs;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.bodypart.BodyPart;
import mchorse.metamorph.bodypart.BodyPartManager;

public final class EntityMorphLimbs
{
    public static final Map<String, String> TABLE;

    static
    {
        Map<String, String> map = new HashMap<String, String>();

        /* ModelBiped fields */
        map.put("bipedHead", "head");
        map.put("bipedHeadwear", "hat");
        map.put("bipedBody", "body");
        map.put("bipedRightArm", "right_arm");
        map.put("bipedLeftArm", "left_arm");
        map.put("bipedRightLeg", "right_leg");
        map.put("bipedLeftLeg", "left_leg");

        map.put("head", "head");
        map.put("body", "body");
        map.put("leg1", "right_hind_leg");
        map.put("leg2", "left_hind_leg");
        map.put("leg3", "right_front_leg");
        map.put("leg4", "left_front_leg");

        TABLE = Collections.unmodifiableMap(map);
    }

    /** One-shot warning keys, so a replayed record cannot spam the log. */
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private EntityMorphLimbs()
    {}

    public static String translate(String limb)
    {
        if (limb == null)
        {
            return null;
        }

        String mapped = TABLE.get(limb);

        if (mapped == null)
        {
            if (looksLegacy(limb) && WARNED.add(limb))
            {
                Metamorph.LOGGER.warn("legacy body-part limb \"{}\" has no model-part mapping - keeping it verbatim; the part will not attach unless the model has a part by that name", limb);
            }

            return limb;
        }

        return mapped;
    }

    public static boolean looksLegacy(String limb)
    {
        for (int i = 0; i < limb.length(); i++)
        {
            if (Character.isUpperCase(limb.charAt(i)))
            {
                return true;
            }
        }

        return false;
    }

    public static int translate(BodyPartManager parts)
    {
        if (parts == null || parts.parts == null)
        {
            return 0;
        }

        int translated = 0;

        for (BodyPart part : parts.parts)
        {
            if (part != null && part.translateLegacyLimb())
            {
                translated += 1;
            }
        }

        return translated;
    }
}
