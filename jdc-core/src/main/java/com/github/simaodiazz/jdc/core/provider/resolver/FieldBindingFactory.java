package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.provider.Codec;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

public interface FieldBindingFactory {

    FieldBinding create(@NotNull Codec<?> codec, @NotNull Field field);

}
