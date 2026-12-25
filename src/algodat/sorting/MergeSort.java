package algodat.sorting;

import algodat.linkedlist.LinkedList;
import algodat.linkedlist.Node;
import java.util.Comparator;

/**
 * Bottom-up merge sort. Runs of width 1, 2, 4, ... are merged in passes, so there is no recursion and
 * the extra space is O(1), an advantage that linked lists have over arrays.
 */
public final class MergeSort {

    private MergeSort() {
    }

    /**
     * Sorts a list in ascending natural order.
     *
     * @param <T> element type
     * @param list any Algodat linked list
     */
    public static <T extends Comparable<? super T>> void sort(LinkedList<T> list) {
        sort(list, Comparator.naturalOrder());
    }

    /**
     * Sorts a list with a custom order.
     *
     * @param <T> element type
     * @param list any Algodat linked list
     * @param order comparator that defines the order
     */
    public static <T> void sort(LinkedList<T> list, Comparator<? super T> order) {
        if (list.getLength() < 2) {
            return;
        }
        Node<T> head = Chain.open(list);
        int length = list.getLength();
        for (long width = 1; width < length; width *= 2) {
            Chain<T> merged = Chain.empty();
            Node<T> rest = head;
            while (rest != null) {
                Node<T> left = rest;
                Node<T> right = cutAfter(left, width);
                rest = cutAfter(right, width);
                merge(left, right, order, merged);
            }
            head = merged.end();
        }
        Chain.close(list, head);
    }

    /** Ends the run that starts at {@code node} after {@code width} nodes and returns what follows. */
    private static <T> Node<T> cutAfter(Node<T> node, long width) {
        for (long i = 1; node != null && i < width; i++) {
            node = node.getNext();
        }
        if (node == null) {
            return null;
        }
        Node<T> rest = node.getNext();
        node.setNext(null);
        return rest;
    }

    private static <T> void merge(Node<T> left, Node<T> right, Comparator<? super T> order, Chain<T> out) {
        while (left != null || right != null) {
            // On a tie the left run wins, which is what makes the sort stable.
            boolean takeLeft = right == null
                    || (left != null && order.compare(left.getData(), right.getData()) <= 0);
            Node<T> taken = takeLeft ? left : right;
            if (takeLeft) {
                left = left.getNext();
            } else {
                right = right.getNext();
            }
            out.add(taken);
        }
    }
}
