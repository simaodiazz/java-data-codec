package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public interface CodecRegistry extends CodecProvider {

    <T> @NotNull CodecRef<T> register(@NotNull Type type, @NotNull Codec<T> codec);

    void unregister(@NotNull Type type);

    static @NotNull CodecRegistryImpl.Builder builder() {
        return CodecRegistryImpl.builder();
    }
}
