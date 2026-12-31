package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import org.jetbrains.annotations.NotNull;

public interface TypeResolver {

    boolean supports(@NotNull TypeContext type);

    <T> Codec<T> resolve(@NotNull TypeContext type);

}
