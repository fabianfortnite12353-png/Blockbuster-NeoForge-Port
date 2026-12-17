package mchorse.blockbuster.legacy;

import java.util.HashMap;
import java.util.Map;

import mchorse.blockbuster.Blockbuster;
import net.minecraft.resources.ResourceLocation;

public final class LegacyBlockEntityIds
{
    public static final String MODEL_LEGACY_KEY = "blockbuster_model_tile_entity";

    public static final String DIRECTOR_LEGACY_KEY = "blockbuster_director_tile_entity";

    /** Canonical modern id of the model block entity type. */
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, MODEL_LEGACY_KEY);

    /** Canonical modern id of the director block entity type. */
    public static final ResourceLocation DIRECTOR = ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, DIRECTOR_LEGACY_KEY);

    private static final Map<String, ResourceLocation> ALIASES = aliases();

    private LegacyBlockEntityIds()
    {}

    private static Map<String, ResourceLocation> aliases()
    {
        Map<String, ResourceLocation> map = new HashMap<String, ResourceLocation>();

        map.put("minecraft:" + MODEL_LEGACY_KEY, MODEL);
        map.put("minecraft:" + DIRECTOR_LEGACY_KEY, DIRECTOR);

        /* The raw registration argument, unnamespaced */
        map.put(MODEL_LEGACY_KEY, MODEL);
        map.put(DIRECTOR_LEGACY_KEY, DIRECTOR);

        map.put(Blockbuster.MOD_ID + ":model", MODEL);

        return Map.copyOf(map);
    }

    public static Map<String, ResourceLocation> aliasTable()
    {
        return ALIASES;
    }

    public static ResourceLocation resolve(String raw)
    {
        ResourceLocation alias = raw == null ? null : ALIASES.get(raw);

        return alias != null ? alias : ResourceLocation.tryParse(raw);
    }
}
