package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

final class AlignedArrayOutputStream extends ByteArrayOutputStream {

    static final int FORMAT_ID = 1;

    public AlignedArrayOutputStream(int capacity) {
        super(capacity);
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
    public void writeBytes(int at, byte @NotNull [] bytes) {
        int adjusted = Math.min(pos, at);
        if (adjusted == pos)
            writeBytes(bytes);
        else System.arraycopy(bytes, 0, arr, adjusted, bytes.length);
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes, int offset, int n) {
        offset = Math.max(0, offset);
        n = Math.min(bytes.length, n - offset);
        ensureCapacity(n + offset);
        System.arraycopy(bytes, offset, arr, pos, n);
        pos += n;
    }

    private void ensureCapacity(int n) {
        int required = pos + n;
        if (required < arr.length)
            return;
        if (required >= DEFAULT_MAX_ARRAY_SIZE)
            throw new ByteArrayCapacityOverflowException("limit exceeded: " + required + " bytes");
        final int half = arr.length >> 1;
        final int grown = Math.max(required, arr.length + half);
        final int len = Math.min(grown, DEFAULT_MAX_ARRAY_SIZE);
        arr = Arrays.copyOf(arr, len);
    }
}
