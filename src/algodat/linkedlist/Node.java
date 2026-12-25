package algodat.linkedlist;

/**
 * A chain link holding one value and a reference to the next link.
 *
 * @param <T> type of the stored value
 */
public class Node<T> {
    private T data;
    private Node<T> next;

    /**
     * Creates an unlinked node.
     *
     * @param data value to store; may be {@code null}
     */
    public Node(T data) {
        this.data = data;
    }

    /** {@return the stored value} */
    public T getData() {
        return data;
    }

    /**
     * Replaces the data.
     *
     * @param data the new value
     */
    public void setData(T data) {
        this.data = data;
    }

    /** {@return the following node, or {@code null}} */
    public Node<T> getNext() {
        return next;
    }

    /**
     * Replaces the next.
     *
     * @param next the node that should follow this one, or {@code null}
     */
    public void setNext(Node<T> next) {
        this.next = next;
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
