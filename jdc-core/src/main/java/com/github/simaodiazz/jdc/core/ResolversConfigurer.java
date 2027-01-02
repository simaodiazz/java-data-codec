package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.provider.factory.TypeFactory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ResolversConfigurer {

    final List<Function<CodecProvider, TypeFactory>> custom = new ArrayList<>();
    boolean defaults = true;

    ResolversConfigurer() { }

    /** Custom resolvers are tried before the default ones, in the order they were added. */
    public @NotNull ResolversConfigurer add(@NotNull Function<CodecProvider, TypeFactory> factory) {
        custom.add(factory);
        return this;
    }

    public @NotNull ResolversConfigurer disableDefaults() {
        defaults = false;
        return this;
    }
}
