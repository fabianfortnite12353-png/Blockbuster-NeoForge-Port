package mchorse.mclib.events;

import mchorse.blockbuster.fabric.Event;
import mchorse.blockbuster.fabric.EventFactory;

import java.util.function.Consumer;

public final class McLibEvents
{
    public static final Event<Consumer<RegisterConfigEvent>> REGISTER_CONFIG =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<RegisterConfigEvent> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<Consumer<RegisterPermissionsEvent>> REGISTER_PERMISSIONS =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<RegisterPermissionsEvent> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<Consumer<MultiskinProcessedEvent>> MULTISKIN_PROCESSED =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<MultiskinProcessedEvent> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    private McLibEvents()
    {}
}
