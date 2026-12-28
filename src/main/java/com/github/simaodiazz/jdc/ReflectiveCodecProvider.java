package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;

public final class ReflectiveCodecProvider implements CodecProvider {

    private final Map<Class<?>, Codec<?>> pending = new HashMap<>();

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
    @SuppressWarnings("unchecked")
    @Override
    public @NotNull <T> Codec<T> codecFor(@NotNull Class<T> type) {
        Codec<T> existing = registry.codecFor(type);
        if (existing != null) {
            return existing;
        }

        existing = (Codec<T>) pending.get(type);
        if (existing != null) {
            pending.remove(type);
            return existing;
        }

        if (!generateMissing)
            throw new CodecMissingException(type);

        pending.put(type, null);
        final List<FieldBinding> bindings = new ArrayList<>();
        for (Class<?> clazz = type; clazz.getSuperclass() != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            final Field[] fields = clazz.getDeclaredFields();
            for (final Field field : fields) {
                field.setAccessible(true);

                final Class<?> fieldType = field.getType();
                final FieldBinding binding = resolvers.stream()
                        .filter(resolver -> resolver.supports(fieldType))
                        .findFirst()
                        .orElseThrow(() -> new UnresolvableTypeException(fieldType))
                        .resolve(field);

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

    public static final class Builder {

        private CodecRegistry registry = CodecRegistry.builder().standards().build();
        private final Set<Function<CodecProvider, TypeResolver>> resolversFactories = new LinkedHashSet<>();
        private boolean generateMissing;

        private Builder() {
        }

        public Builder registry(@NotNull CodecRegistry registry) {
            this.registry = registry;
            return this;
        }

        public Builder resolver(@NotNull Function<CodecProvider, TypeResolver> factory) {
            resolversFactories.add(factory);
            return this;
        }

        public Builder resolvers(@NotNull Collection<Function<CodecProvider, TypeResolver>> resolvers) {
            this.resolversFactories.addAll(resolvers);
            return this;
        }

        public Builder standard() {
            return resolvers(StandardTypeResolvers.STANDARD);
        }

        public Builder generateInMissing() {
            this.generateMissing = true;
            return this;
        }

        public CodecProvider build() {
            final int n = resolversFactories.size();
            final Set<TypeResolver> set = new LinkedHashSet<>(n);
            final ReflectiveCodecProvider provider = new ReflectiveCodecProvider(registry, set, generateMissing);
            final Collection<TypeResolver> fabricated = resolversFactories.stream()
                    .map(e -> e.apply(provider))
                    .toList();
            provider.resolvers.addAll(fabricated);
            return provider;
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
