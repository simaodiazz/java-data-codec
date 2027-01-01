package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

final class StackedArrayOutputStream extends ByteArrayOutputStream {

    public StackedArrayOutputStream(int capacity) {
        super(capacity);
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void writeByte(byte b) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void writeBytes(int at, byte @NotNull [] bytes) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes, int offset, int n) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
