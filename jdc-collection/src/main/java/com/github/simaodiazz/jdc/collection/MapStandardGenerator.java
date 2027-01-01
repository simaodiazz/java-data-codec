package com.github.simaodiazz.jdc.collection;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.IntFunction;

final class MapStandardGenerator {

    static final MapGenerator HASH_MAP = MapStandardGenerator::hashMap;
    static final MapGenerator LINKED_HASH_MAP = MapStandardGenerator::linkedHashMap;
    static final MapGenerator TREE_MAP = MapStandardGenerator::treeMap;
    static final MapGenerator CONCURRENT_HASH_MAP = MapStandardGenerator::concurrentHashMap;
    static final MapGenerator ENUM_MAP = MapStandardGenerator::enumMap;

    static final Map<Type, MapGenerator> STANDARD = Map.ofEntries(
            Map.entry(Map.class, LINKED_HASH_MAP),
            Map.entry(HashMap.class, HASH_MAP),
            Map.entry(LinkedHashMap.class, LINKED_HASH_MAP),
            Map.entry(SortedMap.class, TREE_MAP),
            Map.entry(NavigableMap.class, TREE_MAP),
            Map.entry(TreeMap.class, TREE_MAP),
            Map.entry(ConcurrentMap.class, CONCURRENT_HASH_MAP),
            Map.entry(ConcurrentHashMap.class, CONCURRENT_HASH_MAP),
            Map.entry(EnumMap.class, ENUM_MAP)
    );

    private MapStandardGenerator() { }

    private static <K, V> @NotNull IntFunction<Map<K, V>> hashMap(@NotNull Class<K> key, @NotNull Class<V> value) {
        return HashMap::newHashMap;
    }

    private static <K, V> @NotNull IntFunction<Map<K, V>> linkedHashMap(@NotNull Class<K> key, @NotNull Class<V> value) {
        return LinkedHashMap::newLinkedHashMap;
    }

    private static <K, V> @NotNull IntFunction<Map<K, V>> treeMap(@NotNull Class<K> key, @NotNull Class<V> value) {
        return _ -> new TreeMap<>();
    }

    private static <K, V> @NotNull IntFunction<Map<K, V>> concurrentHashMap(@NotNull Class<K> key, @NotNull Class<V> value) {
        return ConcurrentHashMap::new;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <K, V> @NotNull IntFunction<Map<K, V>> enumMap(@NotNull Class<K> key, @NotNull Class<V> value) {
        return _ -> new EnumMap(key);
    }
}
