package com.github.simaodiazz.jdc.core.model;

public class NodeModel {

    public int value;
    public NodeModel next;

    public NodeModel() { }

    public NodeModel(int value, NodeModel next) {
        this.value = value;
        this.next = next;
    }
}
