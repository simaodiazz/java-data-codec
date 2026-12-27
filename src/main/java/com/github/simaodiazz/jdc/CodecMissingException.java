package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

public final class CodecMissingException extends CodecProviderException {
    public CodecMissingException(@NotNull Class<?> clazz) {
        final String name = clazz.getTypeName();
        super(name);
    }
}
