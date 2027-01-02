package com.github.simaodiazz.jdc.core.provider.factory;

import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecRegistry;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import org.jetbrains.annotations.NotNull;

public interface TypeFactory {

    boolean supports(@NotNull TypeContext type);

    default void register(@NotNull CodecRegistry registry) { }

    <T> Codec<T> resolve(@NotNull TypeContext type);

}
