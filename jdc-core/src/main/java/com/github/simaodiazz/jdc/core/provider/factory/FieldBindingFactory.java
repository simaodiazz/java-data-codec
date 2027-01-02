package com.github.simaodiazz.jdc.core.provider.factory;

import com.github.simaodiazz.jdc.core.provider.Codec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;

public interface FieldBindingFactory {

    FieldBinding create(@Nullable Codec<?> codec, @NotNull Field field);

}
