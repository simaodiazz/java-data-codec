package com.github.simaodiazz.jdc.core;

public final class ByteArrayCapacityOverflowException extends RuntimeException {
    public ByteArrayCapacityOverflowException(String message) {
        super(message);
    }

    public ByteArrayCapacityOverflowException(Throwable cause) {
        super(cause);
    }
}
