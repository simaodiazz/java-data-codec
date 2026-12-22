package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

public class ByteArrayInputStream extends ByteArrayStream implements InputStream {

    public ByteArrayInputStream(byte[] arr) {
        super(arr, 0);
    }

    @Override
    public byte readByte() {
        if (pos + 1 >= arr.length)
            throw new IndexOutOfBoundsException(); // buffer out of bounds
        return arr[pos++];
    }

    @Override
    public byte @NotNull [] readBytes(int n) {
        return readBytes(0, n);
    }

    @Override
    public byte @NotNull [] readBytes(int offset, int n) {
        if (offset + pos + n >= arr.length)
            throw new IndexOutOfBoundsException(); // buffer out of bounds
        byte[] buffer = new byte[n];
        System.arraycopy(arr, offset + pos, buffer, 0, n);
        return buffer;
    }

    @Override
    public byte @NotNull [] readAllBytes() {
        return readBytes(0, arr.length);
    }
}
