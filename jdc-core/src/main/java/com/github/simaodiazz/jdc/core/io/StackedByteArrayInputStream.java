package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

final class StackedByteArrayInputStream extends ByteArrayInputStream {

    public StackedByteArrayInputStream(@NotNull ByteArrayOutputStream stream) {
        super(stream);
        throw new UnsupportedOperationException("not implemented yet");
    }

    public StackedByteArrayInputStream(byte @NotNull [] arr) {
        super(arr);
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public byte readByte() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public byte[] readBytes(int n) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public byte[] readBytes(int offset, int n) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public byte[] readAllBytes() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public int available() {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
