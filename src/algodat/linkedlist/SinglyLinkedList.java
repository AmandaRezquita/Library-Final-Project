package algodat.linkedlist;

/**
 * Null-terminated list with forward links only: the smallest footprint per element.
 *
 * @param <T> element type
 */
public final class SinglyLinkedList<T> extends LinkedList<T> {

    /** Creates an empty list. */
    public SinglyLinkedList() {
    }

    /**
     * Creates a list from its arguments.
     *
     * @param <T> element type
     * @param values initial elements in order
     * @return a new list
     */
    @SafeVarargs
    public static <T> SinglyLinkedList<T> of(T... values) {
        SinglyLinkedList<T> list = new SinglyLinkedList<>();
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
        tail.setNext(null);
    }

    @Override
    public boolean verifyInvariant() {
        int count = 0;
        Node<T> last = null;
        for (Node<T> node = head; node != null && count <= length; node = node.getNext()) {
            last = node;
            count++;
        }
        return count == length && last == tail;
    }

    @Override
    public String toString() {
        return "[" + join(" -> ") + "]";
    }
}
