package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class ByteArrayOutputStream extends ByteArrayStream implements OutputStream {

    public ByteArrayOutputStream(byte @NotNull [] arr) {
        super(arr, 0);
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
        ensureCapacity(n);
        System.arraycopy(bytes, offset, arr, pos, n);
        pos += n;
    }

    public byte @NotNull [] toByteArray() {
        return Arrays.copyOf(arr, pos);
    }

    private void ensureCapacity(int n) {
        int required = pos + n;
        if (required <= arr.length)
            return;
        int grown = required + arr.length + (arr.length >> 1);
        arr = Arrays.copyOf(arr, grown);
    }
}
