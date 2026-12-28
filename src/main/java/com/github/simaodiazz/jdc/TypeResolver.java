package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

public interface TypeResolver {

    boolean supports(@NotNull Class<?> type);

    void resolve(@NotNull ResolveContext context);

}
