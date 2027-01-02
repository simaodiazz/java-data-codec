package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.core.provider.*;
import com.github.simaodiazz.jdc.core.provider.factory.FieldContext;
import com.github.simaodiazz.jdc.core.provider.factory.ProviderAwareFactory;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.function.IntFunction;

public final class MapFactory extends ProviderAwareFactory {

    private final Map<Type, MapGenerator> generators;

    public MapFactory(CodecProvider provider, Map<Type, MapGenerator> generators) {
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
