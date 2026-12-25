package algodat.sorting;

import algodat.linkedlist.LinkedList;
import algodat.linkedlist.Node;
import java.util.Comparator;

/**
 * Insertion sort. Each node is first compared with the end of the sorted chain, which makes already
 * sorted input cost only {@code n - 1} comparisons.
 */
public final class InsertionSort {

    private InsertionSort() {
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
        Node<T> node = Chain.open(list);
        Chain<T> sorted = Chain.empty();
        while (node != null) {
            Node<T> next = node.getNext();
            if (sorted.head == null || order.compare(sorted.tail.getData(), node.getData()) <= 0) {
                sorted.add(node);
                sorted.end();
            } else if (order.compare(node.getData(), sorted.head.getData()) < 0) {
                node.setNext(sorted.head);
                sorted.head = node;
            } else {
                Node<T> before = sorted.head;
                while (order.compare(before.getNext().getData(), node.getData()) <= 0) {
                    before = before.getNext();
                }
                node.setNext(before.getNext());
                before.setNext(node);
            }
            node = next;
        }
        Chain.close(list, sorted.head);
    }
}
