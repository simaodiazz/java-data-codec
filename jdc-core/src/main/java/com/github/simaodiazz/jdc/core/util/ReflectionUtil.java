package com.github.simaodiazz.jdc.core.util;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

@ApiStatus.Internal
public final class ReflectionUtil {

    private ReflectionUtil() {}
    
    public static boolean hasModifier(@NotNull Field field, int modifier) {
        final int modifiers = field.getModifiers();
        return (modifiers & modifier) != 0;
    }
}
