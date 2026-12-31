package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.provider.CodecProvider;

public abstract class ProviderAwareResolver implements TypeResolver {

    protected final CodecProvider provider;

    public ProviderAwareResolver(CodecProvider provider) {
        this.provider = provider;
    }
}
