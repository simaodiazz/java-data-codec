package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

public interface OutputStream {

    void writeByte(byte b);

    void writeBytes(byte @NotNull [] bytes);

    void writeBytes(byte @NotNull [] bytes, int offset, int n);

}
