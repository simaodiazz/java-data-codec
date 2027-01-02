package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class CodecRegistry {

    private final Map<Type, Codec<?>> map;

    public CodecRegistry(@NotNull Map<Type, Codec<?>> map) {
        this.map = map;
    }

    /**
     * @throws ClassCastException cast object with Codec<T>
     */
    @SuppressWarnings("unchecked")
    public <T> @Nullable Codec<T> codecFor(@NotNull TypeContext context) {
        final Type type = context.type();
        return (Codec<T>) map.get(type);
    }

    public <T> void register(@NotNull Type type, @NotNull Codec<T> codec) {
        map.put(type, codec);
    }

    public <T> void registerIfAbsent(@NotNull Type type, @NotNull Codec<T> codec) {
        map.putIfAbsent(type, codec);
    }

    public void unregister(@NotNull Type type) {
        map.remove(type);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final Map<Type, Codec<?>> map = new ConcurrentHashMap<>();

        private Builder() { }

        public <T> Builder codec(@NotNull Type type, @NotNull Codec<T> codec) {
            map.put(type, codec);
            return this;
        }

        /** Strings em UTF-8. */
        public @NotNull Builder string() {
            return string(StandardCharsets.UTF_8);
        }

        /** Strings no formato dado: {@code toBytes} na escrita e {@code fromBytes} na leitura. */
        public @NotNull Builder string(@NotNull Charset charset) {
            final Codec<String> codec = new StringCodec(charset);
            return codec(String.class, codec);
        }

        public @NotNull Builder uuid() {
            return codec(UUID.class, new UuidCodec());
        }

        public @NotNull CodecRegistry build() {
            return new CodecRegistry(map);
        }
    }
}
