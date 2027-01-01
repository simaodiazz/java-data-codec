package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CodecRegistryImpl implements CodecRegistry {

    private final Map<Type, Codec<?>> map;

    public CodecRegistryImpl(@NotNull Map<Type, Codec<?>> map) {
        this.map = map;
    }

    /**
     * @throws ClassCastException cast object with Codec<T>
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable Codec<T> codecFor(@NotNull TypeContext context) {
        final Type type = context.type();
        return (Codec<T>) map.get(type);
    }

    @Override
    public <T> @NotNull Codec<T> register(@NotNull Type type, @NotNull Codec<T> codec) {
        map.put(type, codec);
        return codec;
    }

    @Override
    public void unregister(@NotNull Type type) {
        map.remove(type);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final Map<Type, Codec<?>> map = new ConcurrentHashMap<>();

        private Builder() { }

        public <T> Builder codec(@NotNull Class<T> type, @NotNull Codec<T> codec) {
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
