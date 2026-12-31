package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.Codec;
import com.github.simaodiazz.jdc.FieldBinding;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

@FunctionalInterface
public interface FieldBindingFactory {

    @NotNull FieldBinding create(@NotNull Codec<?> codec, @NotNull Field field);

}
