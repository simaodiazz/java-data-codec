package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;

public interface CodecProvider {

    <T> @Nullable CodecRef<T> codecFor(@NotNull TypeContext type);

    default <T> @Nullable CodecRef<T> codecFor(@NotNull Class<T> clazz) {
        final TypeContext context = TypeContext.onlyType(clazz);
        return codecFor(context);
    }
}
