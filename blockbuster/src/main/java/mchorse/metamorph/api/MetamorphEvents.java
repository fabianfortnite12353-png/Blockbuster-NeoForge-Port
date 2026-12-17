package mchorse.metamorph.api;

import mchorse.metamorph.api.events.AcquireMorphEvent;
import mchorse.metamorph.api.events.MorphActionEvent;
import mchorse.metamorph.api.events.MorphEvent;
import mchorse.metamorph.api.events.RegisterBlacklistEvent;
import mchorse.metamorph.api.events.RegisterRemapEvent;
import mchorse.metamorph.api.events.RegisterSettingsEvent;
import mchorse.metamorph.api.events.ReloadMorphs;
import mchorse.metamorph.api.events.SpawnGhostEvent;
import mchorse.blockbuster.fabric.Event;
import mchorse.blockbuster.fabric.EventFactory;

import java.util.function.Consumer;

public final class MetamorphEvents
{
    @FunctionalInterface
    public interface MorphPreCallback
    {
        boolean onMorph(MorphEvent.Pre event);
    }

    @FunctionalInterface
    public interface AcquireMorphPreCallback
    {
        boolean onAcquire(AcquireMorphEvent.Pre event);
    }

    @FunctionalInterface
    public interface SpawnGhostPreCallback
    {
        boolean onSpawnGhost(SpawnGhostEvent.Pre event);
    }

    public static final Event<MorphPreCallback> MORPH_PRE =
        EventFactory.createArrayBacked(MorphPreCallback.class, callbacks -> event ->
        {
            for (MorphPreCallback callback : callbacks)
            {
                if (callback.onMorph(event))
                {
                    return true;
                }
            }

            return false;
        });

    public static final Event<Consumer<MorphEvent.Post>> MORPH_POST =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<MorphEvent.Post> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<AcquireMorphPreCallback> ACQUIRE_MORPH_PRE =
        EventFactory.createArrayBacked(AcquireMorphPreCallback.class, callbacks -> event ->
        {
            for (AcquireMorphPreCallback callback : callbacks)
            {
                if (callback.onAcquire(event))
                {
                    return true;
                }
            }

            return false;
        });

    public static final Event<Consumer<AcquireMorphEvent.Post>> ACQUIRE_MORPH_POST =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<AcquireMorphEvent.Post> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<SpawnGhostPreCallback> SPAWN_GHOST_PRE =
        EventFactory.createArrayBacked(SpawnGhostPreCallback.class, callbacks -> event ->
        {
            for (SpawnGhostPreCallback callback : callbacks)
            {
                if (callback.onSpawnGhost(event))
                {
                    return true;
                }
            }

            return false;
        });

    public static final Event<Consumer<SpawnGhostEvent.Post>> SPAWN_GHOST_POST =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<SpawnGhostEvent.Post> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<Consumer<MorphActionEvent>> MORPH_ACTION =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<MorphActionEvent> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<Consumer<ReloadMorphs>> RELOAD_MORPHS =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<ReloadMorphs> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<Consumer<RegisterBlacklistEvent>> REGISTER_BLACKLIST =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<RegisterBlacklistEvent> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<Consumer<RegisterSettingsEvent>> REGISTER_SETTINGS =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<RegisterSettingsEvent> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    public static final Event<Consumer<RegisterRemapEvent>> REGISTER_REMAP =
        EventFactory.createArrayBacked(Consumer.class, callbacks -> event ->
        {
            for (Consumer<RegisterRemapEvent> callback : callbacks)
            {
                callback.accept(event);
            }
        });

    private MetamorphEvents()
    {}
}
