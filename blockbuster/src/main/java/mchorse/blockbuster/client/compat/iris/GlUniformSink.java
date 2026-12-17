package mchorse.blockbuster.client.compat.iris;

import java.util.HashMap;
import java.util.Map;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import mchorse.blockbuster.client.compat.iris.ShaderCurveBridge.Sink;

public final class GlUniformSink implements Sink
{
    private static GlUniformSink instance;

    private final Map<Integer, Map<String, Integer>> locations = new HashMap<>();

    private GlUniformSink()
    {}

    public static void install()
    {
        if (instance == null)
        {
            instance = new GlUniformSink();
            ShaderCurveBridge.setSink(instance);
        }
    }

    @Override
    public void pushFloat(String name, float value)
    {
        int program = currentProgram();
        int location = this.location(program, name);

        if (location >= 0)
        {
            GL20.glUniform1f(location, value);
        }
    }

    @Override
    public void pushInt(String name, int value)
    {
        int program = currentProgram();
        int location = this.location(program, name);

        if (location >= 0)
        {
            GL20.glUniform1i(location, value);
        }
    }

    @Override
    public void invalidate()
    {
        this.locations.clear();
    }

    private int location(int program, String name)
    {
        if (program <= 0)
        {
            return -1;
        }

        Map<String, Integer> byName = this.locations.computeIfAbsent(program, key -> new HashMap<>());
        Integer cached = byName.get(name);

        if (cached != null)
        {
            return cached;
        }

        int location = GL20.glGetUniformLocation(program, name);

        byName.put(name, location);

        return location;
    }

    private static int currentProgram()
    {
        return GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
    }
}
