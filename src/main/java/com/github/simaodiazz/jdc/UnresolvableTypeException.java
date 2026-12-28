package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

public class UnresolvableTypeException extends CodecProviderException {
    public UnresolvableTypeException(@NotNull Class<?> type) {
        final String name = type.getName();
        super(name);
    }
}
