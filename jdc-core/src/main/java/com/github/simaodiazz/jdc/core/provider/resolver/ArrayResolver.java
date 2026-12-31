package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecMissingException;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.provider.CodecRef;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Array;

public final class ArrayResolver extends ProviderAwareResolver {

    public ArrayResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull TypeContext context) {
        return context.type() instanceof Class<?> clazz && clazz.isArray();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull TypeContext context) {
        final Class<T> clazz = (Class<T>) context.type();
        final Class<?> component = clazz.getComponentType();
        final TypeContext type = TypeContext.onlyType(component);
        final CodecRef<?> codec = provider.codecFor(type);
        if (codec == null)
            throw new CodecMissingException(clazz);
        return (Codec<T>) create(codec, component);
    }

    @SuppressWarnings("unchecked")
    private static <T> @NotNull Codec<T> create(@NotNull CodecRef<T> codec, @NotNull Class<?> component) {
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
