package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

public interface OutputStream extends Stream {

    void writeByte(byte b);

    void writeBytes(byte @NotNull [] bytes);

    void writeBytes(byte @NotNull [] bytes, int offset, int n);

}
