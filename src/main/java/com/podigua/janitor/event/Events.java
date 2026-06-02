package com.podigua.janitor.event;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

public class Events<T> {
    private static final Events<SettingEvent> SETTINGS= new Events<>();
    private final Set<Consumer<T>> consumers = new LinkedHashSet<>();

    public void add(Consumer<T> consumer) {
        this.consumers.add(consumer);
    }

    public void remove(Consumer<T> consumer) {
        consumers.remove(consumer);
    }

    public void fire(T value) {
        consumers.forEach(consumer -> consumer.accept(value));
    }

    public static Events<SettingEvent> settings() {
        return SETTINGS;
    }
}

