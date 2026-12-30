package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public final class CodecMissingException extends CodecProviderException {
    public CodecMissingException(@NotNull Type type) {
        final String name = type.getTypeName();
        super(name);
    }
}
