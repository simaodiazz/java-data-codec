package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.CodecProvider;
import com.github.simaodiazz.jdc.ProviderAwareResolver;

public abstract class ObjectResolver extends ProviderAwareResolver {

    public ObjectResolver(CodecProvider provider) {
        super(provider);
    }
}
