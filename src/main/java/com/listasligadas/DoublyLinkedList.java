package com.listasligadas;

import java.util.ArrayList;
import java.util.List;

public class DoublyLinkedList {

    private ListNode head;
    private ListNode tail;
    private ListNode current;
    private int size;

    public DoublyLinkedList() {
        head = null;
        tail = null;
        current = null;
        size = 0;
    }

    public void insertAtEnd(TabData data) {
        ListNode node = new ListNode(data);
        if (head == null) {
            head = node;
            tail = node;
            current = node;
        } else {
            node.prev = tail;
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public void insertAt(int index, TabData data) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        if (index == size) {
            insertAtEnd(data);
            return;
        }
        ListNode node = new ListNode(data);
        if (index == 0) {
            node.next = head;
            if (head != null) {
                head.prev = node;
            }
            head = node;
            if (tail == null) {
                tail = node;
            }
            if (current == null) {
                current = node;
            }
            size++;
            return;
        }
        ListNode target = nodeAt(index);
        node.next = target;
        node.prev = target.prev;
        target.prev.next = node;
        target.prev = node;
        size++;
    }

    public List<TabData> getAll() {
        List<TabData> result = new ArrayList<>();
        ListNode cur = head;
        while (cur != null) {
            result.add(cur.data);
            cur = cur.next;
        }
        return result;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public TabData getCurrent() {
        return current != null ? current.data : null;
    }

    public void setCurrentIndex(int index) {
        current = nodeAt(index);
    }

    private ListNode nodeAt(int index) {
        ListNode cur = head;
        for (int i = 0; i < index; i++) {
            cur = cur.next;
        }
        return cur;
    }
}
