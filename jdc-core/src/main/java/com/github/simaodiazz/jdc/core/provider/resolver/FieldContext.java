package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.provider.TypeContext;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Type;

public record FieldContext(@NotNull Type type, @NotNull Field field) implements TypeContext {

    @Override
    public @NotNull Type type() {
        return type;
    }

    @Override
    public @NotNull Field field() {
        return field;
    }
}
