package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class ReflectiveCodecProvider implements CodecProvider {

    private final CodecRegistry registry; // todo change this
    private final Set<TypeResolver> resolvers;
    private final boolean generateMissing;

    public ReflectiveCodecProvider(CodecRegistry registry, Set<TypeResolver> resolvers, boolean generateMissing) {
        this.registry = registry;
        this.resolvers = resolvers;
        this.generateMissing = generateMissing;
    }

    /**
     * @throws CodecMissingException if codec not exists
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public @NotNull <T> Codec<T> codecFor(@NotNull Class<T> type) {
        final Codec<T> existing = registry.codecFor(type);
        if (existing != null)
            return existing;

        final List<FieldBinding> bindings = new ArrayList<>();
        for (Class<?> clazz = type; clazz.getSuperclass() != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            final Field[] fields = clazz.getDeclaredFields();
            for (final Field field : fields) {
                field.setAccessible(true);

                final Class<?> fieldType = field.getType();
                final Codec codec = resolveCodec(fieldType);

                final FieldBinding binding = resolvers.stream();

                bindings.add(binding);
            }
        }

        final TypeCodec<T> codec = new TypeCodec<>(type, bindings);
        registry.register(type, codec);
        return codec;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private @NotNull Codec<Object> resolveCodec(Class<?> clazz) {
        Codec existing = registry.codecFor(clazz);
        if (existing != null)
            return (Codec<Object>) existing;

        if (generateMissing) {
            final Codec generated = codecFor(clazz);
            registry.register(clazz, generated);
            return (Codec<Object>) generated;
        }

        throw new CodecMissingException(clazz);
    }

    private static final class Builder {

        private CodecProvider registry;
        private boolean generateMissing;

        private Builder() {
        }
    }
}
