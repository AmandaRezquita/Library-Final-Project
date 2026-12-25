package algodat.linkedlist;

/**
 * Doubly linked ring. While the list is not empty, {@code tail.next == head} and
 * {@code head.prev == tail}.
 *
 * @param <T> element type
 */
public final class CircularDoublyLinkedList<T> extends DoublyLinkedList<T> {

    /** Creates an empty ring. */
    public CircularDoublyLinkedList() {
    }

    /**
     * Creates a ring from its arguments.
     *
     * @param <T> element type
     * @param values initial elements in order
     * @return a new ring
     */
    @SafeVarargs
    public static <T> CircularDoublyLinkedList<T> of(T... values) {
        CircularDoublyLinkedList<T> list = new CircularDoublyLinkedList<>();
        for (T value : values) {
            list.append(value);
        }
        return list;
    }

    @Override
    protected void seal() {
        link(tail, head);
    }

    /** Advances the ring by one step in O(1): the first element becomes the last. */
    public void rotate() {
        if (length > 1) {
            tail = head;
            head = head.getNext();
        }
    }

    @Override
    public boolean verifyInvariant() {
        if (isEmpty()) {
            return head == null && tail == null;
        }
        return getTail().getNext() == head && getHead().getPrev() == tail && linksAreSymmetric();
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "( )";
        }
        StringBuilder text = new StringBuilder("( ");
        DoubleNode<T> node = getHead();
        do {
            text.append(node).append(" <-> ");
            node = node.getNext();
        } while (node != head);
        return text.append("^").append(head).append(" )").toString();
    }

    @Override
    public String toReverseString() {
        if (isEmpty()) {
            return "( )";
        }
        StringBuilder text = new StringBuilder("( ");
        DoubleNode<T> node = getTail();
        do {
            text.append(node).append(" <-> ");
            node = node.getPrev();
        } while (node != tail);
        return text.append("^").append(tail).append(" )").toString();
    }
}
