package mchorse.mclib.network;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class TargetPoint
{
    public final ResourceKey<Level> dimension;
    public final double x;
    public final double y;
    public final double z;
    public final double range;

    public TargetPoint(ResourceKey<Level> dimension, double x, double y, double z, double range)
    {
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.range = range;
    }

    public TargetPoint(ServerLevel world, double x, double y, double z, double range)
    {
        this(world.dimension(), x, y, z, range);
    }
}
