package algodat.linkedlist;

/**
 * A {@link Node} that also knows its predecessor.
 *
 * <p>Because it is a {@code Node}, every algorithm written for singly linked chains (all of
 * {@code algodat.sorting}, for example) also works on doubly linked lists.
 *
 * @param <T> type of the stored value
 */
public final class DoubleNode<T> extends Node<T> {
    private DoubleNode<T> prev;

    /**
     * Creates an unlinked node.
     *
     * @param data value to store; may be {@code null}
     */
    public DoubleNode(T data) {
        super(data);
    }

    @Override
    public DoubleNode<T> getNext() {
        return (DoubleNode<T>) super.getNext();
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code next} is a plain {@link Node}
     */
    @Override
    public void setNext(Node<T> next) {
        if (next != null && !(next instanceof DoubleNode)) {
            throw new IllegalArgumentException("a DoubleNode can only be linked to another DoubleNode");
        }
        super.setNext(next);
    }

    /** {@return the preceding node, or {@code null}} */
    public DoubleNode<T> getPrev() {
        return prev;
    }

    /**
     * Replaces the prev.
     *
     * @param prev the node that should precede this one, or {@code null}
     */
    public void setPrev(DoubleNode<T> prev) {
        this.prev = prev;
    }
}
