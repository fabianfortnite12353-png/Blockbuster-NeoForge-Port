package mchorse.blockbuster.fabric;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class EntityTrackingEvents
{
    public static final Event<StartTracking> START_TRACKING = EventFactory.voidEvent(StartTracking.class);
    public static final Event<StopTracking> STOP_TRACKING = EventFactory.voidEvent(StopTracking.class);

    @FunctionalInterface
    public interface StartTracking
    {
        void onStartTracking(Entity trackedEntity, ServerPlayer player);
    }

    @FunctionalInterface
    public interface StopTracking
    {
        void onStopTracking(Entity trackedEntity, ServerPlayer player);
    }
}
