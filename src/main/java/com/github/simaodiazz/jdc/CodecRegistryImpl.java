package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class CodecRegistryImpl implements CodecRegistry {

    private final Map<Class<?>, Codec<?>> map;

    public CodecRegistryImpl(Map<Class<?>, Codec<?>> map) {
        this.map = map;
    }

    /**
     * @throws ClassCastException cast object with Codec<T>
     */
    @Override
    @SuppressWarnings("unchecked")
    public @Nullable <T> Codec<T> codecFor(@NotNull Class<T> type) {
        return (Codec<T>) map.get(type);
    }

    @Override
    public <T> void register(@NotNull Class<T> type, @NotNull Codec<T> codec) {
        map.put(type, codec);
    }

    @Override
    public <T> void unregister(@NotNull Class<T> type) {
        map.remove(type);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final Map<Class<?>, Codec<?>> map = new HashMap<>();

        private Builder() { }

        public <T> Builder addCodec(@NotNull Class<T> type, @NotNull Codec<T> codec) {
            map.put(type, codec);
            return this;
        }

        public @NotNull Builder standards() {
            map.putAll(StandardCodecs.STANDARD);
            return this;
        }

        public @NotNull CodecRegistryImpl build() {
            return new CodecRegistryImpl(map);
        }
    }
}
