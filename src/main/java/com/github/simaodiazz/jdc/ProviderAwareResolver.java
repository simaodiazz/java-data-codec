package com.github.simaodiazz.jdc;

public abstract class ProviderAwareResolver implements TypeResolver {

    protected final CodecProvider provider;

    public ProviderAwareResolver(CodecProvider provider) {
        this.provider = provider;
    }
}
