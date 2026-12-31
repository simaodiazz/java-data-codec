package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecMissingException;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Array;
import java.lang.reflect.Type;

public final class ArrayResolver extends ProviderAwareResolver {

    public ArrayResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Type type) {
        return type instanceof Class<?> clazz && clazz.isArray();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Codec<T> resolve(@NotNull Type type) {
        final Class<T> clazz = (Class<T>) type;
        final Class<?> component = clazz.getComponentType();
        final Codec<?> codec = provider.codecFor(component);
        if (codec == null)
            throw new CodecMissingException(clazz);
        return (Codec<T>) create(codec, component);
    }

    @SuppressWarnings("unchecked")
    private static <T> Codec<T> create(@NotNull Codec<T> codec, @NotNull Class<?> component) {
        return new Codec<>() {
            @Override
            public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
                int n = Array.getLength(value);
                stream.writeInt(n);
                for (int i = 0; i < n; i++) {
                    final T element = (T) Array.get(value, i);
                    codec.encode(stream, element);
                }
            }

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
        };
    }
}
