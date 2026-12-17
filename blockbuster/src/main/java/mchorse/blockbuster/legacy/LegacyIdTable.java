package mchorse.blockbuster.legacy;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class LegacyIdTable
{
    public List<String> colors = Collections.emptyList();

    public List<String> woods = Collections.emptyList();

    public Map<String, String> colorFamilies = Collections.emptyMap();

    public Map<String, String> dyeDamageFamilies = Collections.emptyMap();

    public Map<String, WoodFamily> woodFamilies = Collections.emptyMap();

    public Map<String, List<String>> metaBlocks = Collections.emptyMap();

    public Map<String, List<String>> metaItems = Collections.emptyMap();

    public Map<String, String> itemPrefixes = Collections.emptyMap();

    /** Item paths that carry their real identity in NBT, not the id (spawn_egg). */
    public List<String> nullItems = Collections.emptyList();

    public Map<String, String> itemRenames = Collections.emptyMap();
    public Map<String, String> blockRenames = Collections.emptyMap();
    public Map<String, String> entityRenames = Collections.emptyMap();

    public Map<String, String> numericBlocks = Collections.emptyMap();

    public Map<String, String> numericItems = Collections.emptyMap();

    public static class WoodFamily
    {
        public String suffix = "";
        public int mask;
        public int base;
        public int clamp;
    }
}
