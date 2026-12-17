package mchorse.blockbuster.fabric;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public final class ServerEntityEvents
{
    public static final Event<Load> ENTITY_LOAD = EventFactory.voidEvent(Load.class);
    public static final Event<Unload> ENTITY_UNLOAD = EventFactory.voidEvent(Unload.class);

    @FunctionalInterface
    public interface Load
    {
        void onLoad(Entity entity, ServerLevel world);
    }

    @FunctionalInterface
    public interface Unload
    {
        void onUnload(Entity entity, ServerLevel world);
    }
}
