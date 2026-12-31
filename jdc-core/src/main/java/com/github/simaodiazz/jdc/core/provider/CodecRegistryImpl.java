package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CodecRegistryImpl implements CodecRegistry {

    private final Map<Type, CodecRef<?>> map;

    public CodecRegistryImpl(@NotNull Map<Type, CodecRef<?>> map) {
        this.map = map;
    }

    /**
     * @throws ClassCastException cast object with Codec<T>
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable CodecRef<T> codecFor(@NotNull TypeContext context) {
        final Type type = context.type();
        return (CodecRef<T>) map.get(type);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @NotNull CodecRef<T> register(@NotNull Type type, @NotNull Codec<T> codec) {
        return (CodecRef<T>) map.compute(type, (key, existing) -> {
            if (existing == null)
                return CodecRef.from(codec);
            ((CodecRef<T>) existing).set(codec);
            return existing;
        });
    }

    @Override
    public void unregister(@NotNull Type type) {
        map.remove(type);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final Map<Type, CodecRef<?>> map = new ConcurrentHashMap<>();

        private Builder() { }

        public <T> Builder codec(@NotNull Class<T> type, @NotNull Codec<T> codec) {
            final CodecRef<T> ref = CodecRef.from(codec);
            map.put(type, ref);
            return this;
        }

        public @NotNull Builder standards() {
            StandardCodecs.STANDARD.forEach((type, codec) -> map.put(type, CodecRef.from(codec)));
            return this;
        }

        public @NotNull CodecRegistryImpl build() {
            return new CodecRegistryImpl(map);
        }
    }
}
