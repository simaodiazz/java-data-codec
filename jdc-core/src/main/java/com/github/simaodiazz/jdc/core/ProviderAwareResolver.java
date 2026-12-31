package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.CodecProvider;
import com.github.simaodiazz.jdc.TypeResolver;

public abstract class ProviderAwareResolver implements TypeResolver {

    protected final CodecProvider provider;

    public ProviderAwareResolver(CodecProvider provider) {
        this.provider = provider;
    }
}
