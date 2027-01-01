package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public abstract class DelegateOutputStream extends DelegateStream<OutputStream> implements OutputStream {

    public DelegateOutputStream(OutputStream stream) {
        super(stream);
    }

    @Override
    public void writeByte(byte b) {
        stream.writeByte(b);
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes) {
        stream.writeBytes(bytes);
    }

    @Override
    public void writeBytes(int at, byte @NotNull [] bytes) {
        stream.writeBytes(at, bytes);
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes, int offset, int n) {
        stream.writeBytes(bytes, offset, n);
    }

    @Override
    @ApiStatus.Internal
    public int getPosition() {
        return stream.getPosition();
    }
}
