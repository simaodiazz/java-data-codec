package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public interface TypeResolver {

    boolean supports(@NotNull Type type);

    <T> Codec<T> resolve(@NotNull Type type);

}
