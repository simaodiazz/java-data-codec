package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

public abstract class ByteArrayStream {

    protected byte[] arr;
    protected int pos;

    ByteArrayStream(byte[] arr, int pos) {
        this.arr = arr;
        this.pos = pos;
    }

    public static @NotNull ByteArrayOutputStream newOutputStream(int capacity) {
        return new ByteArrayOutputStream(capacity, ByteArrayCapacityFallback.FALLING);
    }

    public static @NotNull ByteArrayInputStream newInputStream(byte @NotNull [] arr) {
        return new ByteArrayInputStream(arr);
    }
}
