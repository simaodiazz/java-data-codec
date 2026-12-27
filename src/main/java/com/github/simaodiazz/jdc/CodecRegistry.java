package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

public interface CodecRegistry extends CodecProvider {

    <T> void register(@NotNull Class<T> type, @NotNull Codec<T> codec);

    <T> void unregister(@NotNull Class<T> type);

    static @NotNull CodecRegistryImpl.Builder builder() {
        return CodecRegistryImpl.builder();
    }
}
