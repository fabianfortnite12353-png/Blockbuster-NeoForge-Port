package mchorse.mclib.utils.resources;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class VanillaTextureMoves
{
    public static final String VANILLA = "minecraft";

    private static final String LEGACY_BLOCKS = "textures/blocks/";
    private static final String MODERN_BLOCKS = "textures/block/";
    private static final String LEGACY_ITEMS = "textures/items/";
    private static final String MODERN_ITEMS = "textures/item/";

    private static final Map<String, String> MOVES;
    private static final Map<String, String> RENAMES;

    static
    {
        Map<String, String> moves = new HashMap<String, String>();

        moves.put("textures/entity/steve.png", "textures/entity/player/wide/steve.png");
        moves.put("textures/entity/alex.png", "textures/entity/player/slim/alex.png");

        MOVES = Collections.unmodifiableMap(moves);

        Map<String, String> renames = new HashMap<String, String>();

        renames.put("fire_layer_0", "fire_0");
        renames.put("fire_layer_1", "fire_1");

        RENAMES = Collections.unmodifiableMap(renames);
    }

    public static String translate(String namespace, String path)
    {
        if (namespace == null || path == null || !VANILLA.equals(namespace))
        {
            return path;
        }

        String moved = MOVES.get(path);

        if (moved != null)
        {
            return moved;
        }

        if (path.startsWith(LEGACY_BLOCKS))
        {
            return MODERN_BLOCKS + rename(path.substring(LEGACY_BLOCKS.length()));
        }

        if (path.startsWith(LEGACY_ITEMS))
        {
            return MODERN_ITEMS + rename(path.substring(LEGACY_ITEMS.length()));
        }

        return path;
    }

    public static boolean isLegacy(String namespace, String path)
    {
        return path != null && !path.equals(translate(namespace, path));
    }

    private static String rename(String file)
    {
        int dot = file.indexOf('.');
        String stem = dot < 0 ? file : file.substring(0, dot);
        String rest = dot < 0 ? "" : file.substring(dot);
        String renamed = RENAMES.get(stem);

        return (renamed == null ? stem : renamed) + rest;
    }

    /** The exact-path move table, for tests and diagnostics. */
    public static Map<String, String> moves()
    {
        return MOVES;
    }

    /** The flattening file-stem rename table, for tests and diagnostics. */
    public static Map<String, String> renames()
    {
        return RENAMES;
    }
}
