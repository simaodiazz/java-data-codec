package com.github.simaodiazz.jdc.collection;

import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.IntFunction;

@FunctionalInterface
public interface MapGenerator {

    <K, V> IntFunction<Map<K, V>> generateFor(@NotNull Class<K> key, @NotNull Class<V> value);

}
