package com.github.simaodiazz.jdc.collection;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class TagsModel {

    @CollectionType(LinkedList.class)
    List<String> linked;

    @CollectionType(TreeSet.class)
    Set<String> sorted;
}
