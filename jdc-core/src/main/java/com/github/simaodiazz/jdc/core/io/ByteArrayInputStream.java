package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

public abstract class ByteArrayInputStream implements InputStream {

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

    public static @NotNull ByteArrayInputStream aligned(@NotNull ByteArrayOutputStream stream) {
        if (stream instanceof AlignedArrayOutputStream)
            return new AlignedByteArrayInputStream(stream);
        final Class<? extends OutputStream> clazz = stream.getClass();
        throw new IncompatibleStreamException(AlignedArrayOutputStream.class, clazz);
    }

    public static @NotNull ByteArrayInputStream aligned(byte @NotNull [] bytes) {
        return new AlignedByteArrayInputStream(bytes);
    }
}
