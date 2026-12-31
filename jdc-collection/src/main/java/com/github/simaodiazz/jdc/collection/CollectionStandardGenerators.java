package com.github.simaodiazz.jdc.collection;

import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.IntFunction;

final class CollectionStandardGenerators {

    static final CollectionGenerator ARRAY_LIST = CollectionStandardGenerators::arrayList;
    static final CollectionGenerator LINKED_LIST = CollectionStandardGenerators::linkedList;
    static final CollectionGenerator HASH_SET = CollectionStandardGenerators::hashSet;
    static final CollectionGenerator LINKED_HASH_SET = CollectionStandardGenerators::linkedHashSet;
    static final CollectionGenerator TREE_SET = CollectionStandardGenerators::treeSet;
    static final CollectionGenerator ARRAY_DEQUE = CollectionStandardGenerators::arrayDeque;

    static final Map<Class<?>, CollectionGenerator> STANDARD = Map.ofEntries(
            Map.entry(Collection.class, ARRAY_LIST),
            Map.entry(List.class, ARRAY_LIST),
            Map.entry(ArrayList.class, ARRAY_LIST),
            Map.entry(LinkedList.class, LINKED_LIST),
            Map.entry(Set.class, LINKED_HASH_SET),
            Map.entry(HashSet.class, HASH_SET),
            Map.entry(LinkedHashSet.class, LINKED_HASH_SET),
            Map.entry(SortedSet.class, TREE_SET),
            Map.entry(NavigableSet.class, TREE_SET),
            Map.entry(TreeSet.class, TREE_SET),
            Map.entry(Queue.class, ARRAY_DEQUE),
            Map.entry(Deque.class, ARRAY_DEQUE),
            Map.entry(ArrayDeque.class, ARRAY_DEQUE)
    );

    private CollectionStandardGenerators() { }

    private static <T> @NotNull IntFunction<Collection<T>> arrayList(@NotNull Class<T> type) {
        return ArrayList::new;
    }

    private static <T> @NotNull IntFunction<Collection<T>> linkedList(@NotNull Class<T> type) {
        return size -> new LinkedList<>();
    }

    private static <T> @NotNull IntFunction<Collection<T>> hashSet(@NotNull Class<T> type) {
        return HashSet::newHashSet;
    }

    private static <T> @NotNull IntFunction<Collection<T>> linkedHashSet(@NotNull Class<T> type) {
        return LinkedHashSet::newLinkedHashSet;
    }

    private static <T> @NotNull IntFunction<Collection<T>> treeSet(@NotNull Class<T> type) {
        return _ -> new TreeSet<>();
    }

    private static <T> @NotNull IntFunction<Collection<T>> arrayDeque(@NotNull Class<T> type) {
        return ArrayDeque::new;
    }
}
