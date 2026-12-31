package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

public abstract class DelegateInputStream extends DelegateStream<InputStream> implements InputStream {

    public DelegateInputStream(InputStream stream) {
        super(stream);
    }

    @Override
    public byte readByte() {
        return stream.readByte();
    }

    @Override
    public byte @NotNull [] readBytes(int n) {
        return stream.readBytes(n);
    }

    @Override
    public byte @NotNull [] readBytes(int offset, int n) {
        return stream.readBytes(offset, n);
    }

    @Override
    public byte @NotNull [] readAllBytes() {
        return stream.readAllBytes();
    }

    @Override
    public int available() {
        return stream.available();
    }
}
