package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

public final class IncompatibleStreamException extends RuntimeException {

    public IncompatibleStreamException(@NotNull Class<? extends OutputStream> expected, @NotNull Class<? extends OutputStream> actual) {
        final String expectedName = expected.getName();
        final String actualName = actual.getName();
        super("incompatible stream: expected " + expectedName + " but got " + actualName);
    }
}
