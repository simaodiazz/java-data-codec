package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.core.provider.*;
import com.github.simaodiazz.jdc.core.provider.resolver.FieldContext;
import com.github.simaodiazz.jdc.core.provider.resolver.ProviderAwareResolver;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

public final class MapResolver extends ProviderAwareResolver {

    private final Map<Type, MapGenerator> generators;

    public MapResolver(CodecProvider provider, Map<Type, MapGenerator> generators) {
        super(provider);
        this.generators = generators;
    }

    @Override
    public boolean supports(@NotNull TypeContext type) {
        return type instanceof FieldContext context
                && context.type() instanceof ParameterizedType parameterized
                && parameterized.getRawType() instanceof Class<?> raw
                && Map.class.isAssignableFrom(raw);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull TypeContext context) {
        final FieldContext contextAsField = (FieldContext) context;

        final ParameterizedType parameterizedType = (ParameterizedType) context.type();
        final var raw = (Class<?>) parameterizedType.getRawType();

        final Class key = (Class<?>) parameterizedType.getActualTypeArguments()[0],
                value = (Class<?>) parameterizedType.getActualTypeArguments()[1];
        final Codec keyCodec = provider.codecFor(key), valueCodec = provider.codecFor(value);

        final DataStruct struct = contextAsField.field().getAnnotation(DataStruct.class);
        final Class<?> type = struct != null ? struct.value() : raw;

        final IntFunction<Map<Object, Object>> function = generators.get(type).generateFor(key, value);
        return new MapCodec<>(keyCodec, valueCodec, function);
    }
}
