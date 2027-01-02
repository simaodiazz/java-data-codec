package com.github.simaodiazz.jdc.core.model;

import com.github.simaodiazz.jdc.core.provider.VariableLength;

public class NodeModel {

    public NodeModel next;

    @VariableLength
    public int value;

    public NodeModel() { }

    public NodeModel(int value, NodeModel next) {
        this.value = value;
        this.next = next;
    }
}
