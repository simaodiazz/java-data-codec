package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public abstract class ByteArrayOutputStream implements OutputStream {

    static final long HEAP_SIZE = Runtime.getRuntime().maxMemory();
    public static final int DEFAULT_MAX_ARRAY_SIZE = (int) Math.min(HEAP_SIZE >> 3, Integer.MAX_VALUE - 8);
    public static final int DEFAULT_CAPACITY = 128;

    protected byte[] arr;
    protected int pos;

    public ByteArrayOutputStream(int capacity) {
        if (capacity < 0)
            throw new IllegalStateException("capacity must not be negative");
        if (capacity <= DEFAULT_MAX_ARRAY_SIZE)
            this.arr = new byte[capacity];
        else
            throw new ByteArrayCapacityOverflowException("limit exceeded: " + capacity + " bytes");
    }

    @Override
    @ApiStatus.Internal
    public int getPosition() {
        return pos;
    }

    public byte @NotNull [] toByteArray() {
        return Arrays.copyOf(arr, pos);
    }

    protected abstract void ensureCapacity(int i);

    public static @NotNull ByteArrayOutputStream aligned() {
        return new ArrayOutputStreamImpl(DEFAULT_CAPACITY);
    }

    public static @NotNull ByteArrayOutputStream aligned(int capacity) {
        return new ArrayOutputStreamImpl(capacity);
    }
}
