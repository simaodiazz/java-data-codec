package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;

public final class ReflectiveCodecProvider implements CodecProvider {

    private final CodecRegistry registry;
    private final Set<TypeResolver> resolvers;
    private final boolean generateMissing;

    public ReflectiveCodecProvider(CodecRegistry registry, Set<TypeResolver> resolvers, boolean generateMissing) {
        this.registry = registry;
        this.resolvers = resolvers;
        this.generateMissing = generateMissing;
    }

    /**
     * @throws CodecMissingException if deferred not exists
     */
    @SuppressWarnings("unchecked")
    @Override
    public @NotNull <T> Codec<T> codecFor(@NotNull Class<T> type) {
        Codec<T> existing = registry.codecFor(type);
        if (existing != null)
            return existing;
        if (generateMissing) {
            final Codec<T> codec = resolvers
                    .stream()
                    .filter(r -> r.supports(type))
                    .findFirst()
                    .orElseThrow(() -> new UnresolvableTypeException(type))
                    .resolve(type);
            registry.register(type, codec);
            return codec;
        }

        throw new CodecMissingException(type);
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
