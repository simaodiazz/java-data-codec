package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.core.provider.*;
import com.github.simaodiazz.jdc.core.provider.resolver.FieldContext;
import com.github.simaodiazz.jdc.core.provider.resolver.ProviderAwareResolver;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.function.IntFunction;

public class CollectionResolver extends ProviderAwareResolver {

    private final Map<Class<?>, CollectionGenerator> generators;

    public CollectionResolver(CodecProvider provider, Map<Class<?>, CollectionGenerator> generators) {
        super(provider);
        this.generators = generators;
    }

    @Override
    public boolean supports(@NotNull TypeContext context) {
        return context instanceof FieldContext field
                && field.type() instanceof ParameterizedType parameterized
                && parameterized.getRawType() instanceof Class<?> raw
                && Collection.class.isAssignableFrom(raw);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull TypeContext context) {
        final FieldContext casted = (FieldContext) context;
        final Type type = casted.type();
        final ParameterizedType parameterized = (ParameterizedType) type;

        final Class<T> generic = (Class<T>) parameterized.getActualTypeArguments()[0];

        final TypeContext genericContext = TypeContext.onlyType(generic);
        final CodecRef<T> codec = provider.codecFor(genericContext);

        if (codec == null)
            throw new CodecMissingException(generic);

        Field field = casted.field();
        final DataStruct annotation = field.getAnnotation(DataStruct.class);
        final Class<?> clazz = annotation.value();
        final IntFunction<Collection<T>> generator = generators.get(clazz != null ? clazz : ArrayList.class).supportFor(generic);

        return (Codec<T>) new CollectionCodec<>(codec, generator);
    }

    public static final class Builder {

        private final Map<Class<?>, CollectionGenerator> generators = new HashMap<>();

        private Builder() { }

        public @NotNull Builder generatorFor(@NotNull Class<?> type, @NotNull CollectionGenerator generator) {
            this.generators.put(type, generator);
            return this;
        }

        public @NotNull Builder standards() {
            this.generators.putAll(CollectionStandardGenerators.STANDARD);
            return this;
        }

        public @NotNull ProviderAwareResolver build(@NotNull CodecProvider provider) {
            return new CollectionResolver(provider, generators);
        }
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }
}
