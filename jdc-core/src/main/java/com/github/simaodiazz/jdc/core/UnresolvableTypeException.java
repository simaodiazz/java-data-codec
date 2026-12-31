package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public class UnresolvableTypeException extends CodecProviderException {
    public UnresolvableTypeException(@NotNull Type type) {
        final String name = type.getTypeName();
        super(name);
    }
}
