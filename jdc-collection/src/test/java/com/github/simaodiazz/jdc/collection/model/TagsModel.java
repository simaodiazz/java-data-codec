package com.github.simaodiazz.jdc.collection.model;

import com.github.simaodiazz.jdc.collection.DataStruct;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class TagsModel {

    @DataStruct(LinkedList.class)
    public List<String> linked;

    @DataStruct(TreeSet.class)
    public Set<String> sorted;
}
