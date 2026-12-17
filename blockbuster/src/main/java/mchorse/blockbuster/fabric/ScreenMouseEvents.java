package mchorse.blockbuster.fabric;

import net.minecraft.client.gui.screens.Screen;

import java.util.Map;
import java.util.WeakHashMap;

public final class ScreenMouseEvents
{
    static final Map<Screen, Event<AfterMouseScroll>> SCROLL = new WeakHashMap<>();

    private ScreenMouseEvents()
    {}

    public static Event<AfterMouseScroll> afterMouseScroll(Screen screen)
    {
        return SCROLL.computeIfAbsent(screen, s -> EventFactory.voidEvent(AfterMouseScroll.class));
    }

    @FunctionalInterface
    public interface AfterMouseScroll
    {
        void afterMouseScroll(Screen screen, double mouseX, double mouseY, double horizontalAmount, double verticalAmount);
    }
}
