package com.github.simaodiazz.jdc.core.provider;

import com.github.simaodiazz.jdc.core.provider.factory.TypeFactory;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;

public final class ReflectiveCodecProvider implements CodecProvider {

    private final CodecRegistry registry;
    private final Set<TypeFactory> resolvers;

    public ReflectiveCodecProvider(CodecRegistry registry, Set<TypeFactory> resolvers) {
        this.registry = registry;
        this.resolvers = resolvers;
    }

    /**
     * @throws CodecMissingException if deferred not exists
     */
    @Override
    public <T> @NotNull Codec<T> codecFor(@NotNull TypeContext context) {
        final Codec<T> existing = registry.codecFor(context);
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
        registry.register(type, codec);
        return codec;
    }

    public static final class Builder {

        private CodecRegistry registry = CodecRegistry.builder().string().build();
        private final Set<Function<CodecProvider, TypeFactory>> resolversFactories = new LinkedHashSet<>();

        private Builder() {
        }

        public @NotNull Builder registry(@NotNull CodecRegistry registry) {
            this.registry = registry;
            return this;
        }

        public @NotNull Builder resolver(@NotNull Function<CodecProvider, TypeFactory> factory) {
            resolversFactories.add(factory);
            return this;
        }

        public @NotNull Builder resolvers(@NotNull Collection<Function<CodecProvider, TypeFactory>> resolvers) {
            this.resolversFactories.addAll(resolvers);
            return this;
        }

        public @NotNull CodecProvider build() {
            final int n = resolversFactories.size();
            final Set<TypeFactory> set = new LinkedHashSet<>(n);
            final ReflectiveCodecProvider provider = new ReflectiveCodecProvider(registry, set);
            final Collection<TypeFactory> fabricated = resolversFactories.stream()
                    .map(e -> e.apply(provider))
                    .toList();
            provider.resolvers.addAll(fabricated);
            fabricated.forEach(resolver -> resolver.register(registry));
            return provider;
        }
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }
}
