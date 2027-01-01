package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecMissingException;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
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
        final Codec<?> codec = provider.codecFor(type);
        if (codec == null)
            throw new CodecMissingException(clazz);
        return (Codec<T>) create(codec, component);
    }

    @SuppressWarnings("unchecked")
    private static <T> @NotNull Codec<T> create(@NotNull Codec<T> codec, @NotNull Class<?> component) {
        return new Codec<>() {
            @Override
            public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
                final Object[] array = (Object[]) value;
                final int n = array.length;
                stream.writeInt(n);
                for (Object o : array) {
                    final T element = (T) o;
                    codec.encode(stream, element);
                }
            }

            @Override
            public T decode(@NotNull DataInputStream stream) {
                int n = stream.readInt();
                final T[] arr = (T[]) Array.newInstance(component, n);
                for (int i = 0; i < n; i++) {
                    T element = codec.decode(stream);
                    arr[i] = element;
                }
                return (T) arr;
            }
        };
    }
}
