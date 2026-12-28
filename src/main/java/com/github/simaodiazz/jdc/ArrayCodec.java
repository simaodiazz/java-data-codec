package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

public class ArrayCodec<T> implements Codec<T> {

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull T value) {

    }

    @Override
    public T decode(@NotNull DataInputStream stream) {
        return null;
    }
}
