package mchorse.mclib.utils.resources;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MultiResourceLocationManager
{
    private static int id = 0;
    private static Map<ResourceLocation, List<Pair>> map = new HashMap<ResourceLocation, List<Pair>>();

    private static Map<Integer, MultiResourceLocation> byId = new HashMap<Integer, MultiResourceLocation>();

    public static synchronized List<MultiResourceLocation> byChild(ResourceLocation child)
    {
        List<MultiResourceLocation> result = new ArrayList<MultiResourceLocation>();

        if (child == null)
        {
            return result;
        }

        net.minecraft.resources.ResourceLocation target = identifier(child);

        if (target == null)
        {
            return result;
        }

        for (List<Pair> pairs : map.values())
        {
            for (Pair pair : pairs)
            {
                for (FilteredResourceLocation location : pair.mrl.children)
                {
                    if (location != null && target.equals(identifier(location.path)))
                    {
                        result.add(pair.mrl);

                        break;
                    }
                }
            }
        }

        return result;
    }

    private static net.minecraft.resources.ResourceLocation identifier(ResourceLocation location)
    {
        if (location == null)
        {
            return null;
        }

        try
        {
            return location.toIdentifier();
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static synchronized int getId(MultiResourceLocation location)
    {
        if (location.children.isEmpty())
        {
            return -1;
        }

        ResourceLocation keyRL = location.children.get(0).path;
        List<Pair> pairs = map.get(keyRL);

        if (pairs == null)
        {
            pairs = new ArrayList<Pair>();

            map.put(keyRL, pairs);
        }

        for (Pair pair : pairs)
        {
            if (pair.mrl.equals(location))
            {
                return pair.id;
            }
        }

        int newId = id;
        MultiResourceLocation stored = location.copy();

        pairs.add(new Pair(newId, stored));
        byId.put(newId, stored);
        id += 1;

        return newId;
    }

    public static synchronized MultiResourceLocation byId(int id)
    {
        return byId.get(id);
    }

    private static class Pair
    {
        public int id;
        public MultiResourceLocation mrl;

        public Pair(int id, MultiResourceLocation mrl)
        {
            this.id = id;
            this.mrl = mrl;
        }
    }
}
