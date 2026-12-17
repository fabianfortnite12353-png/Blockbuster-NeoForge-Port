package mchorse.blockbuster.fabric;

public final class WorldRenderEvents
{
    public static final Event<Start> START = EventFactory.voidEvent(Start.class);
    public static final Event<AfterSetup> AFTER_SETUP = EventFactory.voidEvent(AfterSetup.class);
    public static final Event<BeforeDebugRender> BEFORE_DEBUG_RENDER = EventFactory.voidEvent(BeforeDebugRender.class);
    public static final Event<AfterTranslucent> AFTER_TRANSLUCENT = EventFactory.voidEvent(AfterTranslucent.class);
    public static final Event<Last> LAST = EventFactory.voidEvent(Last.class);
    public static final Event<End> END = EventFactory.voidEvent(End.class);

    @FunctionalInterface
    public interface Start
    {
        void onStart(WorldRenderContext context);
    }

    @FunctionalInterface
    public interface AfterSetup
    {
        void afterSetup(WorldRenderContext context);
    }

    @FunctionalInterface
    public interface BeforeDebugRender
    {
        void beforeDebugRender(WorldRenderContext context);
    }

    @FunctionalInterface
    public interface AfterTranslucent
    {
        void afterTranslucent(WorldRenderContext context);
    }

    @FunctionalInterface
    public interface Last
    {
        void onLast(WorldRenderContext context);
    }

    @FunctionalInterface
    public interface End
    {
        void onEnd(WorldRenderContext context);
    }
}
