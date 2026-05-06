package com.listasligadas;

public class ListNode {

    TabData data;
    ListNode next;
    ListNode prev;

    public ListNode(TabData data) {
        this.data = data;
        this.next = null;
        this.prev = null;
    }
}
