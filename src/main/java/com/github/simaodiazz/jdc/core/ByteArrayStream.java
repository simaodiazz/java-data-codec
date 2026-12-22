package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

public abstract class ByteArrayStream {

    protected byte[] arr;
    protected int pos;

    ByteArrayStream(byte[] arr, int pos) {
        this.arr = arr;
        this.pos = pos;
    }

    public static @NotNull OutputStream newOutputStream(int capacity) {
        byte[] arr = new byte[capacity];
        return new ByteArrayOutputStream(arr);
    }

    public static @NotNull InputStream newInputStream(byte @NotNull [] arr) {
        return new ByteArrayInputStream(arr);
    }
}
