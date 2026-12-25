package algodat.linkedlist;

/**
 * Singly linked ring. While the list is not empty, {@code tail.next == head}.
 *
 * @param <T> element type
 */
public final class CircularSinglyLinkedList<T> extends LinkedList<T> {

    /** Creates an empty ring. */
    public CircularSinglyLinkedList() {
    }

    /**
     * Creates a ring from its arguments.
     *
     * @param <T> element type
     * @param values initial elements in order
     * @return a new ring
     */
    @SafeVarargs
    public static <T> CircularSinglyLinkedList<T> of(T... values) {
        CircularSinglyLinkedList<T> list = new CircularSinglyLinkedList<>();
        for (T value : values) {
            list.append(value);
        }
        return list;
    }

    @Override
    protected Node<T> newNode(T value) {
        return new Node<>(value);
    }

    @Override
    protected void link(Node<T> left, Node<T> right) {
        left.setNext(right);
    }

    @Override
    protected void seal() {
        tail.setNext(head);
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
        int count = 0;
        Node<T> node = head;
        Node<T> last;
        do {
            last = node;
            node = node.getNext();
            count++;
        } while (node != null && node != head && count <= length);
        return node == head && last == tail && count == length;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "( )";
        }
        StringBuilder text = new StringBuilder("( ");
        Node<T> node = head;
        do {
            text.append(node).append(" -> ");
            node = node.getNext();
        } while (node != head);
        return text.append("^").append(head).append(" )").toString();
    }
}
