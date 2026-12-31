package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.core.provider.*;
import com.github.simaodiazz.jdc.core.provider.resolver.FieldContext;
import com.github.simaodiazz.jdc.core.provider.resolver.ProviderAwareResolver;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.util.HashMap;
import java.util.Map;

public final class MapResolver extends ProviderAwareResolver {

    private final Map<Class<?>, MapGenerator> generators;

    public MapResolver(CodecProvider provider, Map<Class<?>, MapGenerator> generators) {
        super(provider);
        this.generators = generators;
    }

    @Override
    public boolean supports(@NotNull TypeContext context) {
        return context instanceof FieldContext field
                && field.type() instanceof ParameterizedType parameterized
                && parameterized.getRawType() instanceof Class<?> clazz
                && Map.class.isAssignableFrom(clazz);
    }

    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull TypeContext context) {
        return null; // TODO
    }

    public static final class Builder {

        private final Map<Class<?>, MapGenerator> generators = new HashMap<>();

    }
}
