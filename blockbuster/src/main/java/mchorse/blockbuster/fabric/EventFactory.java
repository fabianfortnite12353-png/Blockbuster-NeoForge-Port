package mchorse.blockbuster.fabric;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.function.Predicate;

public final class EventFactory
{
    private EventFactory()
    {}

    @SuppressWarnings("unchecked")
    public static <T> Event<T> createArrayBacked(Class<? super T> type, Function<T[], T> invokerFactory)
    {
        return new ArrayBacked<>((Class<T>) type, invokerFactory);
    }

    @SuppressWarnings("unchecked")
    public static <T> Event<T> createArrayBacked(Class<? super T> type, T emptyInvoker, Function<T[], T> invokerFactory)
    {
        ArrayBacked<T> event = new ArrayBacked<>((Class<T>) type, invokerFactory);

        event.invoker = emptyInvoker;

        return event;
    }

    /** Event whose invoker calls every listener (for void callbacks). */
    public static <T> Event<T> voidEvent(Class<T> type)
    {
        return proxied(type, null);
    }

    /** Event whose invoker returns the first result that satisfies {@code stop} (e.g. != PASS). */
    public static <T> Event<T> resultEvent(Class<T> type, Predicate<Object> stop, Object defaultResult)
    {
        return new Proxied<>(type, stop, defaultResult);
    }

    private static <T> Event<T> proxied(Class<T> type, Predicate<Object> stop)
    {
        return new Proxied<>(type, stop, null);
    }

    private static class ArrayBacked<T> extends Event<T>
    {
        private final Class<T> type;
        private final Function<T[], T> factory;
        private final List<T> listeners = new ArrayList<>();

        @SuppressWarnings("unchecked")
        ArrayBacked(Class<T> type, Function<T[], T> factory)
        {
            this.type = type;
            this.factory = factory;
            this.rebuild();
        }

        @SuppressWarnings("unchecked")
        private void rebuild()
        {
            T[] array = this.listeners.toArray((T[]) java.lang.reflect.Array.newInstance(this.type, 0));

            this.invoker = this.factory.apply(array);
        }

        @Override
        public synchronized void register(T listener)
        {
            this.listeners.add(listener);
            this.rebuild();
        }
    }

    private static class Proxied<T> extends Event<T>
    {
        private final List<T> listeners = new CopyOnWriteArrayList<>();

        @SuppressWarnings("unchecked")
        Proxied(Class<T> type, Predicate<Object> stop, Object defaultResult)
        {
            this.invoker = (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[] {type}, (proxy, method, args) ->
            {
                if (method.getDeclaringClass() == Object.class)
                {
                    return method.getName().equals("toString") ? "EventInvoker" : method.invoke(this, args);
                }

                Object result = defaultResult;

                for (T listener : this.listeners)
                {
                    try
                    {
                        Object r = method.invoke(listener, args);

                        if (stop != null && r != null && stop.test(r))
                        {
                            return r;
                        }

                        if (stop != null && r != null && result == null)
                        {
                            result = r;
                        }
                    }
                    catch (InvocationTargetException e)
                    {
                        throw e.getCause();
                    }
                }

                return result;
            });
        }

        @Override
        public void register(T listener)
        {
            this.listeners.add(listener);
        }
    }
}
