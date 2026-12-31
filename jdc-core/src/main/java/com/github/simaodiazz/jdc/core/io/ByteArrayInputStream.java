package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

public class ByteArrayInputStream implements InputStream {

    protected final byte[] arr;
    protected int pos;

    public ByteArrayInputStream(@NotNull ByteArrayOutputStream stream) {
        this.arr = stream.toByteArray();
        this.pos = 0;
    }

    public ByteArrayInputStream(byte @NotNull [] arr) {
        this.arr = arr;
        this.pos = 0;
    }

    /**
     * @throws IndexOutOfBoundsException if don't have byte to read
     */
    @Override
    public byte readByte() {
        if (pos >= arr.length)
            throw new IndexOutOfBoundsException();
        return arr[pos++];
    }

    /**
     * @throws IndexOutOfBoundsException if don't have n bytes to be readed
     */
    @Override
    public byte @NotNull [] readBytes(int n) {
        return readBytes(0, n);
    }

    /**
     * @throws IndexOutOfBoundsException if don't have n bytes from (offset + pos) to be readed
     */
    @Override
    public byte @NotNull [] readBytes(int offset, int n) {
        if (offset + pos + n > arr.length)
            throw new IndexOutOfBoundsException();
        final byte[] buffer = new byte[n];
        System.arraycopy(arr, offset + pos, buffer, 0, n);
        this.pos += offset + n;
        return buffer;
    }

    @Override
    public byte @NotNull [] readAllBytes() {
        this.pos = 0;
        return readBytes(0, arr.length);
    }

    @Override
    public int available() {
        return arr.length - pos;
    }
}
