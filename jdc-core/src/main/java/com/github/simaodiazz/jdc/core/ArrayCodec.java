package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Array;

public class ArrayCodec<T> implements Codec<T> {

    private final Class<?> component;
    private final Codec<T> codec;

    public ArrayCodec(Class<?> component, Codec<T> codec) {
        this.component = component;
        this.codec = codec;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
        int n = Array.getLength(value);
        stream.writeInt(n);
        for (int i = 0; i < n; i++) {
            final T element = (T) Array.get(value, i);
            codec.encode(stream, element);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public T decode(@NotNull DataInputStream stream) {
        int n = stream.readInt();
        final Object arr = Array.newInstance(component, n);
        for (int i = 0; i < n; i++) {
            T element = codec.decode(stream);
            Array.set(arr, i, element);
        }
        return (T) arr;
    }
}
