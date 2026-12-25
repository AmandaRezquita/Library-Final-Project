package algodat.sorting;

import algodat.linkedlist.LinkedList;
import algodat.linkedlist.Node;

/**
 * Growing chain of nodes with O(1) append. Shared by the sorting algorithms, which take nodes out
 * of a list, arrange them in chains and hand the result back.
 */
final class Chain<T> {
    Node<T> head;
    Node<T> tail;

    /** Appends one node; whatever follows it is ignored until {@link #end()} is called. */
    void add(Node<T> node) {
        if (head == null) {
            head = node;
        } else {
            tail.setNext(node);
        }
        tail = node;
    }

    /** Terminates the chain with {@code null} and returns its head. */
    Node<T> end() {
        if (tail != null) {
            tail.setNext(null);
        }
        return head;
    }

    /** Detaches the nodes of a list as a null-terminated chain, opening the ring if there is one. */
    static <T> Node<T> open(LinkedList<T> list) {
        list.getTail().setNext(null);
        return list.getHead();
    }

    /** Gives a sorted chain back to its list, which then repairs tail, back-links and ring. */
    static <T> void close(LinkedList<T> list, Node<T> head) {
        list.setHead(head);
        list.restoreLinks();
    }

    private Chain() {
    }

    static <T> Chain<T> empty() {
        return new Chain<>();
    }
}
