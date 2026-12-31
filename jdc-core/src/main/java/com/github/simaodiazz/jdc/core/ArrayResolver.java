package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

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
        final Codec<?> array = new ArrayCodec<>(component, codec);
        return (Codec<T>) array;
    }
}
