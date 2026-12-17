package mchorse.blockbuster.client.render;

import java.util.Arrays;
import java.util.List;
import javax.vecmath.Vector3d;
import mchorse.mclib.utils.Interpolations;

public final class RenderLastSort
{
    private RenderLastSort()
    {}

    public static int compare(double distA, double distB)
    {
        return distA == distB ? 0 : (distB - distA > 0 ? 1 : -1);
    }

    public static Vector3d lerpPos(double prevX, double x, double prevY, double y, double prevZ, double z, float partialTicks)
    {
        return new Vector3d(
            Interpolations.lerp(prevX, x, partialTicks),
            Interpolations.lerp(prevY, y, partialTicks),
            Interpolations.lerp(prevZ, z, partialTicks));
    }

    public static double distanceSq(IRenderLast item, float partialTicks, double originX, double originY, double originZ)
    {
        Vector3d pos = item.getRenderLastPos(partialTicks);

        double dx = pos.x - originX;
        double dy = pos.y - originY;
        double dz = pos.z - originZ;

        return dx * dx + dy * dy + dz * dz;
    }

    public static int compare(IRenderLast a, IRenderLast b, float partialTicks, double originX, double originY, double originZ)
    {
        return compare(distanceSq(a, partialTicks, originX, originY, originZ),
            distanceSq(b, partialTicks, originX, originY, originZ));
    }

    public static void sort(List<IRenderLast> list, float partialTicks, double originX, double originY, double originZ)
    {
        int size = list.size();

        if (size < 2)
        {
            return;
        }

        Keyed[] keyed = new Keyed[size];

        for (int i = 0; i < size; i++)
        {
            IRenderLast item = list.get(i);

            keyed[i] = new Keyed(item, distanceSq(item, partialTicks, originX, originY, originZ));
        }

        Arrays.sort(keyed, (a, b) -> compare(a.distanceSq, b.distanceSq));

        for (int i = 0; i < size; i++)
        {
            list.set(i, keyed[i].item);
        }
    }

    /** Decoration holder: one per element per frame, instead of two per comparison. */
    private static final class Keyed
    {
        final IRenderLast item;
        final double distanceSq;

        Keyed(IRenderLast item, double distanceSq)
        {
            this.item = item;
            this.distanceSq = distanceSq;
        }
    }
}
