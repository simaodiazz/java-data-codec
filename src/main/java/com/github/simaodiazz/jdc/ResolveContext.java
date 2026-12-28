package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

public record ResolveContext(
        @NotNull Class<?> type,
        @NotNull DeferredCodec<?> deferred,
        @NotNull Field field
) { }
