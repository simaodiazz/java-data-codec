package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

public final class ArrayResolver extends ProviderAwareResolver {

    public ArrayResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return type.isArray();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Codec<T> resolve(@NotNull Class<T> type) {
        final Class<?> component = type.getComponentType();
        final Codec<?> codec = provider.codecFor(component);
        if (codec == null)
            throw new CodecMissingException(type);
        final Codec<?> array = new ArrayCodec<>(component, codec);
        return (Codec<T>) array;
    }
}
