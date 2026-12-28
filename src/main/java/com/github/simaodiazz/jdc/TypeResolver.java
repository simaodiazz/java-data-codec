package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

public interface TypeResolver {

    boolean supports(@NotNull Class<?> type);

    <T> Codec<T> resolve(@NotNull Class<T> type);

}
