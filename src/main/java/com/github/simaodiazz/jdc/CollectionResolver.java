package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

public class CollectionResolver extends ProviderAwareResolver {

    public CollectionResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Type type) {
        return type instanceof ParameterizedType parameterized
                && parameterized.getRawType() instanceof Class<?> raw
                && Collection.class.isAssignableFrom(raw);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Codec<T> resolve(@NotNull Type type) {
        final ParameterizedType parameterized = (ParameterizedType) type;
        final Class<?> generic = (Class<?>) parameterized.getActualTypeArguments()[0];
        final Codec<?> codec = provider.codecFor(generic);
        if (codec == null)
            throw new CodecMissingException(generic);
        return (Codec<T>) new CollectionCodec<T>((Codec<T>) codec, ArrayList::new);
    }
}
