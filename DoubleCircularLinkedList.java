public class DoubleCircularLinkedList<T> {

    private DoubleNode<T> head;
    private int counter;

    // ------------------------------------------------------------------ //
    //  Constructor                                                          //
    // ------------------------------------------------------------------ //

    public DoubleCircularLinkedList() {
        head    = null;
        counter = 0;
    }

    // ------------------------------------------------------------------ //
    //  Basic queries                                                        //
    // ------------------------------------------------------------------ //

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return counter;
    }

    // ------------------------------------------------------------------ //
    //  Internal helper – returns the last node via head.prev               //
    //  (no tail field is stored; the circular link gives O(1) access)      //
    // ------------------------------------------------------------------ //

    private DoubleNode<T> getTail() {
        return head.prev;
    }

    // ------------------------------------------------------------------ //
    //  Insertion                                                            //
    // ------------------------------------------------------------------ //

    /** Inserts a new node at the beginning of the list. */
    public void addFirst(T data) {
        DoubleNode<T> newNode = new DoubleNode<>(data);

        if (isEmpty()) {
            newNode.setNext(newNode);
            newNode.setPrev(newNode);
            head = newNode;
        } else {
            DoubleNode<T> tail = getTail();
            newNode.setNext(head);
            newNode.setPrev(tail);
            tail.setNext(newNode);
            head.setPrev(newNode);
            head = newNode;
        }
        counter++;
    }

    /** Inserts a new node at the end of the list. */
    public void addLast(T data) {
        DoubleNode<T> newNode = new DoubleNode<>(data);

        if (isEmpty()) {
            newNode.setNext(newNode);
            newNode.setPrev(newNode);
            head = newNode;
        } else {
            DoubleNode<T> tail = getTail();
            newNode.setNext(head);
            newNode.setPrev(tail);
            tail.setNext(newNode);
            head.setPrev(newNode);
        }
        counter++;
    }

    /** Inserts a new node at the given 0-based position. */
    public void addAt(int position, T data) {
        if (position < 0 || position > counter) {
            throw new IndexOutOfBoundsException(
                    "Position " + position + " is out of bounds for size " + counter);
        }

        if (position == 0) {
            addFirst(data);
            return;
        }
        if (position == counter) {
            addLast(data);
            return;
        }

        DoubleNode<T> current = head;
        for (int i = 0; i < position - 1; i++) {
            current = current.getNext();
        }

        DoubleNode<T> newNode  = new DoubleNode<>(data);
        DoubleNode<T> nextNode = current.getNext();

        newNode.setNext(nextNode);
        newNode.setPrev(current);
        current.setNext(newNode);
        nextNode.setPrev(newNode);
        counter++;
    }

    // ------------------------------------------------------------------ //
    //  Removal                                                              //
    // ------------------------------------------------------------------ //

    /** Removes and returns the first element. */
    public T removeFirst() {
        checkNotEmpty();
        T data = head.getData();

        if (counter == 1) {
            head = null;
        } else {
            DoubleNode<T> tail    = getTail();
            DoubleNode<T> newHead = head.getNext();
            newHead.setPrev(tail);
            tail.setNext(newHead);
            head = newHead;
        }
        counter--;
        return data;
    }

    /** Removes and returns the last element (uses head.prev – no tail field). */
    public T removeLast() {
        checkNotEmpty();
        DoubleNode<T> tail = getTail();
        T data = tail.getData();

        if (counter == 1) {
            head = null;
        } else {
            DoubleNode<T> newTail = tail.getPrev();
            newTail.setNext(head);
            head.setPrev(newTail);
        }
        counter--;
        return data;
    }

    /** Removes and returns the element at the given 0-based position. */
    public T removeAt(int position) {
        checkIndex(position);

        if (position == 0)          return removeFirst();
        if (position == counter - 1) return removeLast();

        DoubleNode<T> current = head;
        for (int i = 0; i < position; i++) {
            current = current.getNext();
        }

        T data = current.getData();
        current.getPrev().setNext(current.getNext());
        current.getNext().setPrev(current.getPrev());
        counter--;
        return data;
    }

    /** Removes the first occurrence of the given value. Returns true if found. */
    public boolean remove(T data) {
        if (isEmpty()) return false;

        DoubleNode<T> current = head;
        for (int i = 0; i < counter; i++) {
            if (current.getData().equals(data)) {
                removeAt(i);
                return true;
            }
            current = current.getNext();
        }
        return false;
    }

    // ------------------------------------------------------------------ //
    //  Access                                                               //
    // ------------------------------------------------------------------ //

    /** Returns (without removing) the element at the given 0-based position. */
    public T get(int position) {
        checkIndex(position);
        DoubleNode<T> current = head;
        for (int i = 0; i < position; i++) {
            current = current.getNext();
        }
        return current.getData();
    }

    public boolean contains(T data) {
        if (isEmpty()) return false;
        DoubleNode<T> current = head;
        do {
            if (current.getData().equals(data)) return true;
            current = current.getNext();
        } while (current != head);
        return false;
    }

    // ------------------------------------------------------------------ //
    //  Traversal                                                            //
    // ------------------------------------------------------------------ //

    /** Prints every node from head to tail (forward direction). */
    public void traverseForward() {
        if (isEmpty()) {
            System.out.println("[ lista vacía ]");
            return;
        }
        System.out.print("HEAD <-> ");
        DoubleNode<T> current = head;
        do {
            System.out.print(current.getData() + " <-> ");
            current = current.getNext();
        } while (current != head);
        System.out.println("(HEAD)  [circular]");
    }

    /** Prints every node from tail to head (backward direction). */
    public void traverseBackward() {
        if (isEmpty()) {
            System.out.println("[ lista vacía ]");
            return;
        }
        System.out.print("TAIL <-> ");
        DoubleNode<T> tail    = getTail();
        DoubleNode<T> current = tail;
        do {
            System.out.print(current.getData() + " <-> ");
            current = current.getPrev();
        } while (current != tail);
        System.out.println("(TAIL)  [circular]");
    }

    // ------------------------------------------------------------------ //
    //  Utilities                                                            //
    // ------------------------------------------------------------------ //

    public void clear() {
        head    = null;
        counter = 0;
    }

    @Override
    public String toString() {
        if (isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[ ");
        DoubleNode<T> current = head;
        do {
            sb.append(current.getData());
            current = current.getNext();
            if (current != head) sb.append(" <-> ");
        } while (current != head);
        sb.append(" ] (circular, size=").append(counter).append(")");
        return sb.toString();
    }

    // ------------------------------------------------------------------ //
    //  Private guards                                                       //
    // ------------------------------------------------------------------ //

    private void checkNotEmpty() {
        if (isEmpty()) throw new RuntimeException("La lista está vacía");
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= counter) {
            throw new IndexOutOfBoundsException(
                    "Índice " + index + " fuera de rango para tamaño " + counter);
        }
    }
}
