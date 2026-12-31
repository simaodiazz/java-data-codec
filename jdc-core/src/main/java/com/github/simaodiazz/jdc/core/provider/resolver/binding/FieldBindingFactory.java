package com.github.simaodiazz.jdc.core.provider.resolver.binding;

import com.github.simaodiazz.jdc.core.provider.CodecRef;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

@FunctionalInterface
public interface FieldBindingFactory {

    @NotNull FieldBinding create(@NotNull CodecRef<?> codec, @NotNull Field field);

}
