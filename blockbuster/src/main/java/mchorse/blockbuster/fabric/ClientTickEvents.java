package mchorse.blockbuster.fabric;

import net.minecraft.client.Minecraft;

public final class ClientTickEvents
{
    public static final Event<StartTick> START_CLIENT_TICK = EventFactory.voidEvent(StartTick.class);
    public static final Event<EndTick> END_CLIENT_TICK = EventFactory.voidEvent(EndTick.class);

    @FunctionalInterface
    public interface StartTick
    {
        void onStartTick(Minecraft client);
    }

    @FunctionalInterface
    public interface EndTick
    {
        void onEndTick(Minecraft client);
    }
}
