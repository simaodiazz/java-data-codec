package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.CodecRegistry;
import com.github.simaodiazz.jdc.StandardCodecs;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public final class CodecRegistryImpl implements CodecRegistry {

    private final Map<Type, Codec<?>> map;

    public CodecRegistryImpl(Map<Type, Codec<?>> map) {
        this.map = map;
    }

    /**
     * @throws ClassCastException cast object with Codec<T>
     */
    @Override
    @SuppressWarnings("unchecked")
    public @Nullable <T> Codec<T> codecFor(@NotNull Type type) {
        return (Codec<T>) map.get(type);
    }

    @Override
    public <T> void register(@NotNull Type type, @NotNull Codec<T> codec) {
        map.put(type, codec);
    }

    @Override
    public void unregister(@NotNull Type type) {
        map.remove(type);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final Map<Type, Codec<?>> map = new HashMap<>();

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
