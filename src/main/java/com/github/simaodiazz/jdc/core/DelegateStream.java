package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

public abstract class DelegateStream<T> {

    protected final T stream;

    public DelegateStream(@NotNull T stream) {
        this.stream = stream;
    }
}
