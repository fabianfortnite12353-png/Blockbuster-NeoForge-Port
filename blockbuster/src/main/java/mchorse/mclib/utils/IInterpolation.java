package mchorse.mclib.utils;

import net.minecraft.network.chat.Component;

public interface IInterpolation
{
    public float interpolate(float a, float b, float x);

    public double interpolate(double a, double b, double x);

    public default String getName()
    {
        return Component.translatable(this.getKey()).getString();
    }

    public String getKey();

    public default String getTooltip()
    {
        return Component.translatable(this.getTooltipKey()).getString();
    }

    public String getTooltipKey();
}
