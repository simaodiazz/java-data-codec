package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

final class AlignedByteArrayInputStream extends ByteArrayInputStream {

    public AlignedByteArrayInputStream(@NotNull ByteArrayOutputStream stream) {
        super(stream);
    }

    public AlignedByteArrayInputStream(byte @NotNull [] arr) {
        super(arr);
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
