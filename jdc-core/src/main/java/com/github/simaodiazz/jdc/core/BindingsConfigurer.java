package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.provider.resolver.binding.ChainBindingFactory;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.FlatBindingFactory;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.NodeBindingFactory;
import org.jetbrains.annotations.NotNull;

public final class BindingsConfigurer {

    FlatBindingFactory flat = FlatBindingFactory.standard();
    NodeBindingFactory node = new ChainBindingFactory();

    BindingsConfigurer() { }

    public @NotNull BindingsConfigurer flat(@NotNull FlatBindingFactory factory) {
        flat = factory;
        return this;
    }

    public @NotNull BindingsConfigurer node(@NotNull NodeBindingFactory factory) {
        node = factory;
        return this;
    }
}
