package com.github.simaodiazz.jdc.core.provider;

import com.github.simaodiazz.jdc.core.provider.resolver.TypeResolver;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;

public final class ReflectiveCodecProvider implements CodecProvider {

    private final CodecRegistry registry;
    private final Set<TypeResolver> resolvers;

    public ReflectiveCodecProvider(CodecRegistry registry, Set<TypeResolver> resolvers) {
        this.registry = registry;
        this.resolvers = resolvers;
    }

    /**
     * @throws CodecMissingException if deferred not exists
     */
    @Override
    public <T> @NotNull CodecRef<T> codecFor(@NotNull TypeContext context) {
        final CodecRef<T> existing = registry.codecFor(context);
        if (existing != null)
            return existing;
        final Type type = context.type();
        final Codec<T> codec = resolvers
                .stream()
                .filter(r -> r.supports(context))
                .findFirst()
                .orElseThrow(() -> new UnresolvableTypeException(type))
                .resolve(context);
        if (codec == null)
            throw new CodecMissingException(type);
        return registry.register(type, codec);
    }

    public static final class Builder {

        private CodecRegistry registry = CodecRegistry.builder().standards().build();
        private final Set<Function<CodecProvider, TypeResolver>> resolversFactories = new LinkedHashSet<>();

        private Builder() {
        }

        public @NotNull Builder registry(@NotNull CodecRegistry registry) {
            this.registry = registry;
            return this;
        }

        public @NotNull Builder resolver(@NotNull Function<CodecProvider, TypeResolver> factory) {
            resolversFactories.add(factory);
            return this;
        }

        public @NotNull Builder resolvers(@NotNull Collection<Function<CodecProvider, TypeResolver>> resolvers) {
            this.resolversFactories.addAll(resolvers);
            return this;
        }

        public @NotNull CodecProvider build() {
            final int n = resolversFactories.size();
            final Set<TypeResolver> set = new LinkedHashSet<>(n);
            final ReflectiveCodecProvider provider = new ReflectiveCodecProvider(registry, set);
            final Collection<TypeResolver> fabricated = resolversFactories.stream()
                    .map(e -> e.apply(provider))
                    .toList();
            provider.resolvers.addAll(fabricated);
            return provider;
        }
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }
}
