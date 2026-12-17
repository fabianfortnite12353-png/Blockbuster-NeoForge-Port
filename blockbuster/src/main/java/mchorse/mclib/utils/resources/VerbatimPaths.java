package mchorse.mclib.utils.resources;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class VerbatimPaths
{
    /** Hard cap on distinct sanitized keys held (see class javadoc). */
    public static final int LIMIT = 8192;

    private static final Map<String, Set<String>> TABLE = new ConcurrentHashMap<String, Set<String>>();

    private static String key(String namespace, String sanitizedPath)
    {
        return namespace + ":" + sanitizedPath;
    }

    public static void record(String namespace, String sanitizedPath, String verbatimPath)
    {
        if (namespace == null || sanitizedPath == null || verbatimPath == null
            || sanitizedPath.equals(verbatimPath))
        {
            return;
        }

        String key = key(namespace, sanitizedPath);
        Set<String> set = TABLE.get(key);

        if (set != null)
        {
            /* Fast path: already known. */
            if (set.contains(verbatimPath))
            {
                return;
            }
        }
        else if (TABLE.size() >= LIMIT)
        {
            return;
        }
        else
        {
            set = TABLE.computeIfAbsent(key,
                (k) -> Collections.synchronizedSet(new LinkedHashSet<String>()));
        }

        set.add(verbatimPath);
    }

    public static List<String> candidates(String namespace, String sanitizedPath)
    {
        Set<String> set = namespace == null || sanitizedPath == null
            ? null : TABLE.get(key(namespace, sanitizedPath));

        if (set == null)
        {
            return Collections.emptyList();
        }

        synchronized (set)
        {
            return new ArrayList<String>(set);
        }
    }

    /** Test/reload hook. */
    public static void clear()
    {
        TABLE.clear();
    }

    /** Number of distinct sanitized keys currently held. */
    public static int size()
    {
        return TABLE.size();
    }
}
