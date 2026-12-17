package mchorse.blockbuster.client.render;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class RenderLastSweep
{
    private RenderLastSweep()
    {}

    public static <T> List<T> missing(Collection<? extends T> alive, Collection<?> rendered, Collection<?> queued)
    {
        List<T> result = new ArrayList<T>();

        if (alive == null || alive.isEmpty())
        {
            return result;
        }

        for (T actor : alive)
        {
            if (contains(rendered, actor) || contains(queued, actor))
            {
                continue;
            }

            result.add(actor);
        }

        return result;
    }

    private static boolean contains(Collection<?> collection, Object item)
    {
        if (collection == null || collection.isEmpty())
        {
            return false;
        }

        for (Object element : collection)
        {
            if (element == item)
            {
                return true;
            }
        }

        return false;
    }
}
