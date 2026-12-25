package algodat.sorting;

import algodat.linkedlist.LinkedList;
import algodat.linkedlist.Node;
import java.util.Comparator;

/**
 * Selection sort. Repeatedly unlinks the first smallest node and moves it to the sorted chain. Moving
 * nodes instead of swapping values keeps equal elements in their original order.
 */
public final class SelectionSort {

    private SelectionSort() {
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
        Node<T> unsorted = Chain.open(list);
        Chain<T> sorted = Chain.empty();
        while (unsorted != null) {
            Node<T> smallest = unsorted;
            Node<T> beforeSmallest = null;
            for (Node<T> node = unsorted; node.getNext() != null; node = node.getNext()) {
                if (order.compare(node.getNext().getData(), smallest.getData()) < 0) {
                    beforeSmallest = node;
                    smallest = node.getNext();
                }
            }
            if (beforeSmallest == null) {
                unsorted = smallest.getNext();
            } else {
                beforeSmallest.setNext(smallest.getNext());
            }
            sorted.add(smallest);
        }
        Chain.close(list, sorted.end());
    }
}
