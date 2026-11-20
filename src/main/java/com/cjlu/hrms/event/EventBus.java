package com.cjlu.hrms.event;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Minimal Observer implementation used to decouple the services from the screens.
 *
 * <p>Services publish a {@link DataChangedEvent}; the dashboards, tables and the audit writer
 * subscribe. Adding a new screen therefore never means editing a service.</p>
 */
public final class EventBus {

    private static final EventBus INSTANCE = new EventBus();

    private final Map<Class<?>, List<Consumer<?>>> listeners = new ConcurrentHashMap<>();

    /**
     * Public so a test can build an isolated bus instead of sharing the application-wide one.
     * Production code always uses {@link #getInstance()}.
     */
    public EventBus() {
    }

    public static EventBus getInstance() {
        return INSTANCE;
    }

    public <E> void subscribe(Class<E> type, Consumer<E> listener) {
        listeners.computeIfAbsent(type, key -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public <E> void unsubscribe(Class<E> type, Consumer<E> listener) {
        List<Consumer<?>> registered = listeners.get(type);
        if (registered != null) {
            registered.remove(listener);
        }
    }

    @SuppressWarnings("unchecked")
    public void publish(Object event) {
        for (Consumer<?> listener : listeners.getOrDefault(event.getClass(), List.of())) {
            ((Consumer<Object>) listener).accept(event);
        }
    }
}