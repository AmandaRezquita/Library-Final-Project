package algodat.sorting;

import algodat.linkedlist.LinkedList;
import algodat.linkedlist.Node;
import java.util.Comparator;

/**
 * Bubble sort. Each pass stops at the position of the previous pass's last swap, so a sorted list is
 * recognised after one pass of {@code n - 1} comparisons.
 */
public final class BubbleSort {

    private BubbleSort() {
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
        Node<T> before = new Node<>(null);
        before.setNext(Chain.open(list));
        Node<T> sentinel = before;
        Node<T> sortedFrom = null;
        boolean swapped = true;
        while (swapped) {
            swapped = false;
            Node<T> boundary = sortedFrom;
            before = sentinel;
            while (before.getNext().getNext() != boundary) {
                Node<T> left = before.getNext();
                Node<T> right = left.getNext();
                if (order.compare(left.getData(), right.getData()) > 0) {
                    left.setNext(right.getNext());
                    right.setNext(left);
                    before.setNext(right);
                    swapped = true;
                    sortedFrom = left;
                }
                before = before.getNext();
            }
        }
        Chain.close(list, sentinel.getNext());
    }
}
