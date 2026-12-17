package mchorse.blockbuster.fabric;

import net.minecraft.client.gui.screens.Screen;

import java.util.Map;
import java.util.WeakHashMap;

public final class ScreenKeyboardEvents
{
    static final Map<Screen, Event<AfterKeyPress>> KEY = new WeakHashMap<>();

    private ScreenKeyboardEvents()
    {}

    public static Event<AfterKeyPress> afterKeyPress(Screen screen)
    {
        return KEY.computeIfAbsent(screen, s -> EventFactory.voidEvent(AfterKeyPress.class));
    }

    @FunctionalInterface
    public interface AfterKeyPress
    {
        void afterKeyPress(Screen screen, int key, int scancode, int modifiers);
    }
}
