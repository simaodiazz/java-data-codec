package com.github.simaodiazz.jdc.core.provider.resolver.binding;

import com.github.simaodiazz.jdc.core.provider.Codec;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

@FunctionalInterface
public interface FieldBindingFactory {

    @NotNull FieldBinding create(@NotNull Codec<?> codec, @NotNull Field field);

}
