package algodat.linkedlist;

/**
 * Null-terminated list whose nodes link both ways. Both ends are O(1) and positional access walks
 * at most {@code n / 2} links because it starts from the closer end.
 *
 * @param <T> element type
 */
public class DoublyLinkedList<T> extends LinkedList<T> {

    /** Creates an empty list. */
    public DoublyLinkedList() {
    }

    /**
     * Creates a list from its arguments.
     *
     * @param <T> element type
     * @param values initial elements in order
     * @return a new list
     */
    @SafeVarargs
    public static <T> DoublyLinkedList<T> of(T... values) {
        DoublyLinkedList<T> list = new DoublyLinkedList<>();
        for (T value : values) {
            list.append(value);
        }
        return list;
    }

    @Override
    public DoubleNode<T> getHead() {
        return (DoubleNode<T>) head;
    }

    @Override
    public DoubleNode<T> getTail() {
        return (DoubleNode<T>) tail;
    }

    @Override
    protected Node<T> newNode(T value) {
        return new DoubleNode<>(value);
    }

    @Override
    protected void link(Node<T> left, Node<T> right) {
        left.setNext(right);
        if (right != null) {
            ((DoubleNode<T>) right).setPrev((DoubleNode<T>) left);
        }
    }

    @Override
    protected void seal() {
        getTail().setNext(null);
        getHead().setPrev(null);
    }

    @Override
    protected Node<T> nodeAt(int index) {
        requireIndex(index);
        if (index < length / 2) {
            return super.nodeAt(index);
        }
        DoubleNode<T> node = getTail();
        for (int i = length - 1; i > index; i--) {
            node = node.getPrev();
        }
        return node;
    }

    /** {@return the elements from tail to head, produced by following {@code prev} links} */
    public String toReverseString() {
        StringBuilder text = new StringBuilder("[");
        DoubleNode<T> node = getTail();
        for (int i = 0; i < length; i++) {
            text.append(i == 0 ? "" : " <-> ").append(node);
            node = node.getPrev();
        }
        return text.append("]").toString();
    }

    /** Prints {@link #toReverseString()} on its own line. */
    public void printReverse() {
        System.out.println(toReverseString());
    }

    @Override
    public boolean verifyInvariant() {
        if (isEmpty()) {
            return head == null && tail == null;
        }
        return getHead().getPrev() == null && getTail().getNext() == null && linksAreSymmetric();
    }

    /** {@return whether {@code node.next.prev == node} holds between head and tail} */
    final boolean linksAreSymmetric() {
        DoubleNode<T> node = getHead();
        for (int i = 1; i < length; i++) {
            DoubleNode<T> next = node.getNext();
            if (next == null || next.getPrev() != node) {
                return false;
            }
            node = next;
        }
        return node == tail;
    }

    @Override
    public String toString() {
        return "[" + join(" <-> ") + "]";
    }
}
