package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.provider.CodecRegistry;
import com.github.simaodiazz.jdc.core.provider.ReflectiveCodecProvider;
import com.github.simaodiazz.jdc.core.provider.resolver.ArrayResolver;
import com.github.simaodiazz.jdc.core.provider.resolver.ObjectResolver;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.FlatBindingFactory;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.NodeBindingFactory;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ObjectMapperFactory {

    private ObjectMapperFactory() { }

    public static @NotNull ObjectMapper create() {
        return builder().build();
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private Supplier<CodecRegistry> registry = () -> CodecRegistry.builder().standards().build();
        private final ResolversConfigurer resolvers = new ResolversConfigurer();
        private final BindingsConfigurer bindings = new BindingsConfigurer();
        private final StreamConfigurer stream = new StreamConfigurer();

        private Builder() { }

        public @NotNull Builder registry(@NotNull Supplier<CodecRegistry> supplier) {
            registry = supplier;
            return this;
        }

        public @NotNull Builder resolvers(@NotNull Consumer<ResolversConfigurer> customizer) {
            customizer.accept(resolvers);
            return this;
        }

        public @NotNull Builder bindings(@NotNull Consumer<BindingsConfigurer> customizer) {
            customizer.accept(bindings);
            return this;
        }

        public @NotNull Builder stream(@NotNull Consumer<StreamConfigurer> customizer) {
            customizer.accept(stream);
            return this;
        }

        public @NotNull ObjectMapper build() {
            final ReflectiveCodecProvider.Builder provider = ReflectiveCodecProvider.builder()
                    .registry(registry.get());
            resolvers.custom.forEach(provider::resolver);
            if (resolvers.defaults) {
                final FlatBindingFactory flat = bindings.flat;
                final NodeBindingFactory node = bindings.node;
                provider.resolver(ArrayResolver::new);
                provider.resolver(p -> new ObjectResolver(p, flat, node));
            }
            return new ObjectMapperImpl(provider.build(), stream.initialCapacity);
        }
    }
}
