package com.github.simaodiazz.jdc.core.model;

public class NodeModel {

    public NodeModel next;
    public int value;

    public NodeModel() { }

    public NodeModel(int value, NodeModel next) {
        this.value = value;
        this.next = next;
    }
}
