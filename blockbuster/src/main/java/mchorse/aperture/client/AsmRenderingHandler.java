package mchorse.aperture.client;

import java.util.HashMap;

public class AsmRenderingHandler
{
    public static final HashMap<Curve, Double> values = new HashMap<Curve, Double>();

    public static double getOption(Curve option, double defaultValue)
    {
        Double value = values.get(option);

        if (value != null)
        {
            return value;
        }
        else
        {
            return defaultValue;
        }
    }

    public static float celestialFraction(double degrees)
    {
        double angle = degrees % 360.0;

        if (angle < 0)
        {
            angle += 360.0;
        }

        return (float) (angle / 360.0);
    }

    public static enum Curve
    {
        SkyR, SkyG, SkyB,
        CloudR, CloudG, CloudB,
        FogR, FogG, FogB,
        FogStart, FogEnd, FogDensity,
        CelestialAngle;
    }
}
