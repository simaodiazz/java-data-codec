package com.github.simaodiazz.jdc.core.provider.factory;

import com.github.simaodiazz.jdc.core.provider.CodecProvider;

public abstract class ProviderAwareFactory implements TypeFactory {

    protected final CodecProvider provider;

    public ProviderAwareFactory(CodecProvider provider) {
        this.provider = provider;
    }
}
