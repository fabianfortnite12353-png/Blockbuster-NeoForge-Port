package mchorse.blockbuster.fabric;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.Map;
import java.util.WeakHashMap;

public final class ScreenEvents
{
    public static final Event<AfterInit> AFTER_INIT = EventFactory.voidEvent(AfterInit.class);

    static final Map<Screen, Event<AfterRender>> RENDER = new WeakHashMap<>();

    private ScreenEvents()
    {}

    public static Event<AfterRender> afterRender(Screen screen)
    {
        return RENDER.computeIfAbsent(screen, s -> EventFactory.voidEvent(AfterRender.class));
    }

    @FunctionalInterface
    public interface AfterInit
    {
        void afterInit(Minecraft client, Screen screen, int scaledWidth, int scaledHeight);
    }

    @FunctionalInterface
    public interface AfterRender
    {
        void afterRender(Screen screen, GuiGraphics drawContext, int mouseX, int mouseY, float tickDelta);
    }
}
