package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface ByteArrayCapacityFallback {

    ByteArrayCapacityFallback FALLING = (_, _, required) -> {
        throw new IllegalStateException("Buffer limit exceeded: " + required + " bytes");
    };

    byte @NotNull [] resolve(byte @NotNull [] arr, int pos, long required);

    default byte @NotNull [] resolveInitial(int capacity) {
        final byte[] dummy = new byte[0];
        return resolve(dummy, 0, capacity);
    }
}
