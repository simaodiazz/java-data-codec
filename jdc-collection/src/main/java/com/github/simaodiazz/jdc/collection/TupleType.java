package com.github.simaodiazz.jdc.collection;

import org.jetbrains.annotations.NotNull;

public record TupleType<K, V>(@NotNull Class<K> key, @NotNull Class<V> value) { }
