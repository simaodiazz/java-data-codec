package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

public final class ReflectiveCodecProvider implements CodecProvider {

    private final CodecProvider registry;

    public ReflectiveCodecProvider(@NotNull CodecProvider registry) {
        this.registry = registry;
    }

    @Override
    public @NotNull <T> Codec<T> codecFor(@NotNull Class<T> type) {
        for (Class<?> clazz = type; clazz.getSuperclass() != null; clazz = clazz.getSuperclass()) {
            final Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {

            }
        }
        return null;
    }
}
