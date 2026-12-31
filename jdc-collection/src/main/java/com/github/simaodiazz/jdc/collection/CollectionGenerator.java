package com.github.simaodiazz.jdc.collection;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.function.IntFunction;

@FunctionalInterface
public interface CollectionGenerator {

    <T> @NotNull IntFunction<Collection<T>> supportFor(@NotNull Class<T> type);

}
