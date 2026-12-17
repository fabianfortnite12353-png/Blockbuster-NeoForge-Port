package mchorse.blockbuster.client.compat.iris;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ShaderPackDenyList
{
    /** Pseudo pack name denying an option regardless of which pack is loaded. */
    public static final String GLOBAL = "*";

    private static final Map<String, Set<String>> DENIED = new LinkedHashMap<>();

    static
    {
    }

    private ShaderPackDenyList()
    {}

    /** Register a denial. Package-visible so tests can exercise the mechanism. */
    static void deny(String pack, String option)
    {
        DENIED.computeIfAbsent(normalize(pack), k -> new LinkedHashSet<>()).add(option);
    }

    /** Drop every registered denial (tests only; production never calls this). */
    static void clear()
    {
        DENIED.clear();
    }

    public static boolean isDenied(String pack, String option)
    {
        if (option == null)
        {
            return false;
        }

        Set<String> global = DENIED.get(GLOBAL);

        if (global != null && global.contains(option))
        {
            return true;
        }

        if (pack == null)
        {
            return false;
        }

        Set<String> denied = DENIED.get(normalize(pack));

        return denied != null && denied.contains(option);
    }

    /** The names denied for a pack, for diagnostics. Never {@code null}. */
    public static Set<String> denied(String pack)
    {
        Set<String> denied = DENIED.get(normalize(pack));

        return denied == null ? Collections.emptySet() : Collections.unmodifiableSet(denied);
    }

    public static boolean isEmpty()
    {
        return DENIED.isEmpty();
    }

    private static String normalize(String pack)
    {
        if (pack == null)
        {
            return "";
        }

        String name = pack.trim().toLowerCase(Locale.ROOT);

        if (name.endsWith(".zip"))
        {
            name = name.substring(0, name.length() - 4);
        }

        return name;
    }
}
