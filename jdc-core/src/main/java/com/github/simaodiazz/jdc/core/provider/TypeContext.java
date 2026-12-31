package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public interface TypeContext {

    @NotNull Type type();

    static @NotNull TypeContext onlyType(@NotNull Type type) {
        return () -> type;
    }
}
