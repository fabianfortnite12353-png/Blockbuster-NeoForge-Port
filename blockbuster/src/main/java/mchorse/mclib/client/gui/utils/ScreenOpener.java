package mchorse.mclib.client.gui.utils;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenOpener
{
    public static final Consumer<Screen> DEFAULT = (screen) ->
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null)
        {
            mc.setScreen(screen);
        }
    };

    /** The active screen setter. Tests replace it; production leaves it alone. */
    public static Consumer<Screen> opener = DEFAULT;

    private ScreenOpener()
    {}

    /** Display a screen through the current {@link #opener}. */
    public static void open(Screen screen)
    {
        opener.accept(screen);
    }

    /** Test hook: restore the production screen setter. */
    public static void reset()
    {
        opener = DEFAULT;
    }
}
