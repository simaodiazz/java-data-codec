package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public final class UnresolvableTypeException extends CodecProviderException {
    public UnresolvableTypeException(@NotNull Type type) {
        final String name = type.getTypeName();
        super(name);
    }
}
