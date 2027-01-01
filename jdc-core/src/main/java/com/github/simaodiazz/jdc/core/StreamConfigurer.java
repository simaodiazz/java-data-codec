package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

public final class StreamConfigurer {

    int initialCapacity = 128;

    StreamConfigurer() { }

    public @NotNull StreamConfigurer initialCapacity(int capacity) {
        if (capacity < 0)
            throw new IllegalArgumentException("capacity must not be negative: " + capacity);
        initialCapacity = capacity;
        return this;
    }
}
