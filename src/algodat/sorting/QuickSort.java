package algodat.sorting;

import algodat.linkedlist.LinkedList;
import algodat.linkedlist.Node;
import java.util.Comparator;

/**
 * Quicksort with a median-of-three pivot and a three-way partition. Sorted, reversed and
 * duplicate-heavy inputs, the classic traps, stay at O(n log n) or better.
 */
public final class QuickSort {

    private QuickSort() {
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
        Chain.close(list, sort(Chain.open(list), null, order));
    }

    /** Sorts a chain and returns it with {@code suffix} attached behind its last node. */
    private static <T> Node<T> sort(Node<T> chain, Node<T> suffix, Comparator<? super T> order) {
        while (chain != null) {
            T pivot = medianOfThree(chain, order);
            Chain<T> less = Chain.empty();
            Chain<T> equal = Chain.empty();
            Chain<T> greater = Chain.empty();
            for (Node<T> node = chain; node != null; node = node.getNext()) {
                int side = order.compare(node.getData(), pivot);
                (side < 0 ? less : side > 0 ? greater : equal).add(node);
            }
            less.end();
            greater.end();
            // Recurse into the greater part, loop on the smaller values.
            equal.tail.setNext(sort(greater.head, suffix, order));
            suffix = equal.head;
            chain = less.head;
        }
        return suffix;
    }

    private static <T> T medianOfThree(Node<T> chain, Comparator<? super T> order) {
        Node<T> middle = chain;
        Node<T> last = chain;
        while (last.getNext() != null) {
            last = last.getNext();
            if (last.getNext() != null) {
                last = last.getNext();
                middle = middle.getNext();
            }
        }
        T a = chain.getData();
        T b = middle.getData();
        T c = last.getData();
        if (order.compare(a, b) > 0) {
            T swap = a;
            a = b;
            b = swap;
        }
        if (order.compare(b, c) <= 0) {
            return b;
        }
        return order.compare(a, c) > 0 ? a : c;
    }
}
