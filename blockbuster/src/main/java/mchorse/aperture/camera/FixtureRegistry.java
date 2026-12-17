package mchorse.aperture.camera;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import mchorse.aperture.camera.fixtures.AbstractFixture;
import mchorse.mclib.utils.Color;

import java.util.HashMap;
import java.util.Map;

public class FixtureRegistry
{
    /**
     * Bi-directional map between class and byte ID
     */
    public static final BiMap<Class<? extends AbstractFixture>, Byte> CLASS_TO_ID = HashBiMap.create();

    public static final BiMap<String, Class<? extends AbstractFixture>> NAME_TO_CLASS = HashBiMap.create();

    public static final Map<String, Byte> NAME_TO_ID = new HashMap<String, Byte>();

    /**
     * Client information about camera fixtures, such as title, color, etc.
     */
    public static Map<Class<? extends AbstractFixture>, FixtureInfo> CLIENT = new HashMap<Class<? extends AbstractFixture>, FixtureInfo>();

    /**
     * Next available id
     */
    private static byte NEXT_ID = 0;

    public static byte getNextId()
    {
        return NEXT_ID;
    }

    public static FixtureInfo getInfo(byte type)
    {
        return FixtureRegistry.CLIENT.get(FixtureRegistry.CLASS_TO_ID.inverse().get(type));
    }

    /**
     * Create camera from type
     */
    public static AbstractFixture fromType(byte type, long duration) throws Exception
    {
        Class<? extends AbstractFixture> clazz = CLASS_TO_ID.inverse().get(type);

        if (clazz == null)
        {
            throw new Exception("Camera fixture by type '" + type + "' wasn't found!");
        }

        return clazz.getConstructor(long.class).newInstance(duration);
    }

    public static void register(String name, Class<? extends AbstractFixture> clazz)
    {
        if (CLASS_TO_ID.containsKey(clazz))
        {
            return;
        }

        CLASS_TO_ID.put(clazz, NEXT_ID);
        NAME_TO_ID.put(name, NEXT_ID);
        NAME_TO_CLASS.put(name, clazz);

        NEXT_ID++;
    }

    public static void registerClient(Class<? extends AbstractFixture> clazz, String title, Color color)
    {
        Byte type = CLASS_TO_ID.get(clazz);

        if (type == null)
        {
            return;
        }

        CLIENT.put(clazz, new FixtureInfo(type.byteValue(), title, color));
    }

    public static class FixtureInfo
    {
        public byte type;
        public String title;
        public Color color;

        public FixtureInfo(byte type, String title, Color color)
        {
            this.type = type;
            this.title = title;
            this.color = color;
        }
    }
}
