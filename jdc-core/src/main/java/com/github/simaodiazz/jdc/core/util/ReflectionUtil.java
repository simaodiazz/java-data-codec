package com.github.simaodiazz.jdc.core.util;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

@ApiStatus.Internal
public final class ReflectionUtil {

    @FunctionalInterface
    public interface ReflectiveConsumer<A, B> {
        void accept(A a, B b) throws IllegalAccessException;
    }

    private ReflectionUtil() {}
    
    public static boolean hasModifier(@NotNull Field field, int modifier) {
        final int modifiers = field.getModifiers();
        return (modifiers & modifier) != 0;
    }

    public static <A, B> BiConsumer<A, B> unchecked(@NotNull ReflectiveConsumer<A, B> action) {
        return (a, b) -> {
            try {
                action.accept(a, b);
            } catch (IllegalAccessException exception) {
                throw new RuntimeException(exception);
            }
        };
    }

    @SuppressWarnings("unchecked")
    public static <T> Supplier<T> supplierFor(@NotNull Class<T> clazz) {
        try {
            final var lookup = MethodHandles.privateLookupIn(clazz, MethodHandles.lookup());
            final var constructor = lookup.findConstructor(clazz, MethodType.methodType(void.class));
            final var site = LambdaMetafactory.metafactory(
                    lookup,
                    "get",
                    MethodType.methodType(Supplier.class),
                    MethodType.methodType(Object.class),
                    constructor,
                    MethodType.methodType(clazz)
            );
            return (Supplier<T>) site.getTarget().invoke();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
