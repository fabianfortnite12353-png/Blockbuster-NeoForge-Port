package mchorse.chameleon.lib.data.animation;

import mchorse.mclib.math.molang.expressions.MolangExpression;
import net.minecraft.core.Direction;

public class AnimationVector
{
    public AnimationVector prev;
    public AnimationVector next;

    public double time;
    public AnimationInterpolation interp = AnimationInterpolation.LINEAR;
    public MolangExpression x;
    public MolangExpression y;
    public MolangExpression z;

    public MolangExpression preX;
    public MolangExpression preY;
    public MolangExpression preZ;

    public double getLengthInTicks()
    {
        return this.next == null ? 0 : (this.next.time - this.time) * 20D;
    }

    public MolangExpression getStart(Direction.Axis axis)
    {
        if (axis == Direction.Axis.X)
        {
            return this.x;
        }
        else if (axis == Direction.Axis.Y)
        {
            return this.y;
        }

        return this.z;
    }

    public MolangExpression getEnd(Direction.Axis axis)
    {
        if (axis == Direction.Axis.X)
        {
            return this.next == null ? this.x : this.next.preX;
        }
        else if (axis == Direction.Axis.Y)
        {
            return this.next == null ? this.y : this.next.preY;
        }

        return this.next == null ? this.z : this.next.preZ;
    }
}
