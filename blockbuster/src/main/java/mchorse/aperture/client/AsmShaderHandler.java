package mchorse.aperture.client;

import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleConsumer;

public class AsmShaderHandler
{
    public static final String uniformPrefix = "_uniform_";

    public static final Map<String, Integer> uniform1i = new HashMap<String, Integer>();

    public static final Map<String, Float> uniform1f = new HashMap<String, Float>();

    public static float sunPathRotation;

    public static DoubleConsumer sunPathRotationSink = (value) -> {};

    protected AsmShaderHandler()
    {}

    public static void reset()
    {
        uniform1i.clear();
        uniform1f.clear();
    }
}
