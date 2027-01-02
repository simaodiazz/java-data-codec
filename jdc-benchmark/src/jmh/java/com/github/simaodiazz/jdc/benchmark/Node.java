package com.github.simaodiazz.jdc.benchmark;

import com.github.simaodiazz.jdc.core.provider.VariableLength;
import java.io.Serializable;

public class Node implements Serializable {

    @VariableLength
    public int value;
    public Node next;

    static Node chain(int length) {
        Node head = null;
        for (int i = length; i > 0; i--) {
            final Node node = new Node();
            node.value = i;
            node.next = head;
            head = node;
        }
        return head;
    }
}
