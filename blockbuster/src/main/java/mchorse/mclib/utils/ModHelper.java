package mchorse.mclib.utils;

public class ModHelper
{
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    public static String getCallerModId()
    {
        return WALKER.walk(frames -> frames
            .map(frame -> frame.getDeclaringClass().getName())
            .filter(name -> !name.equals("mchorse.mclib.utils.ModHelper"))
            .filter(name -> !name.equals("mchorse.mclib.client.gui.utils.KeybindManager"))
            .findFirst()
            .map(ModHelper::modIdOf)
            .orElse(""));
    }

    public static String modIdOf(String className)
    {
        if (className.startsWith("mchorse.blockbuster."))
        {
            return "blockbuster";
        }
        else if (className.startsWith("mchorse.metamorph."))
        {
            return "metamorph";
        }
        else if (className.startsWith("mchorse.aperture."))
        {
            return "aperture";
        }
        else if (className.startsWith("mchorse.mclib."))
        {
            return "mclib";
        }

        return "";
    }
}
