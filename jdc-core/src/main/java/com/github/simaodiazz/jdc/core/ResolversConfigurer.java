package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.provider.resolver.TypeResolver;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ResolversConfigurer {

    final List<Function<CodecProvider, TypeResolver>> custom = new ArrayList<>();
    boolean defaults = true;

    ResolversConfigurer() { }

    /** Custom resolvers are tried before the default ones, in the order they were added. */
    public @NotNull ResolversConfigurer add(@NotNull Function<CodecProvider, TypeResolver> factory) {
        custom.add(factory);
        return this;
    }

    public @NotNull ResolversConfigurer disableDefaults() {
        defaults = false;
        return this;
    }
}
