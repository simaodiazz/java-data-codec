package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class ByteArrayOutputStream implements OutputStream {

    private static final long HEAP_SIZE = Runtime.getRuntime().maxMemory();
    public static final int DEFAULT_MAX_ARRAY_SIZE = (int) Math.min(HEAP_SIZE >> 3, Integer.MAX_VALUE - 8);

    protected final ByteArrayCapacityFallback fallback;

    protected byte[] arr;
    protected int pos;

    ByteArrayOutputStream(int capacity, @NotNull ByteArrayCapacityFallback fallback) {
        this.fallback = fallback;
        this.arr = capacity <= DEFAULT_MAX_ARRAY_SIZE ? new byte[capacity] : fallback.resolveInitial(capacity);
    }

    @Override
    public void writeByte(byte b) {
        ensureCapacity(1);
        arr[pos++] = b;
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes) {
        writeBytes(bytes, 0, bytes.length);
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes, int offset, int n) {
        offset = Math.max(0, offset);
        n = Math.min(bytes.length, n - offset);
        ensureCapacity(n + offset);
        System.arraycopy(bytes, offset, arr, pos, n);
        pos += n;
    }

    public byte @NotNull [] toByteArray() {
        return Arrays.copyOf(arr, pos);
    }

    private void ensureCapacity(int n) {
        int required = pos + n;
        if (required < arr.length)
            return;
        if (required < DEFAULT_MAX_ARRAY_SIZE) {
            final int half = arr.length >> 1;
            final int grown = Math.max(required, arr.length + half);
            final int len = Math.min(grown, DEFAULT_MAX_ARRAY_SIZE);
            arr = Arrays.copyOf(arr, len);
            return;
        }
        arr = fallback.resolve(arr, pos, n);
    }
}
