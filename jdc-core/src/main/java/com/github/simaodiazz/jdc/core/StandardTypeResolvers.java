package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.ArrayResolver;
import com.github.simaodiazz.jdc.ChainResolver;
import com.github.simaodiazz.jdc.CodecProvider;
import com.github.simaodiazz.jdc.TypeResolver;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public final class StandardTypeResolvers {

    public static final Collection<Function<CodecProvider, TypeResolver>> STANDARD = List.of(
            ArrayResolver::new,
            CollectionResolver::new,
            provider -> new ChainResolver(provider, com.github.simaodiazz.jdc.FlatBindingFactory.standard(), new ChainBindingFactory())
    );

    private StandardTypeResolvers() { }
}
