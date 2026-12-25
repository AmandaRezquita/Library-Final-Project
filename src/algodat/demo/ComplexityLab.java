package algodat.demo;

import algodat.linkedlist.DoublyLinkedList;
import algodat.linkedlist.LinkedList;
import algodat.linkedlist.SinglyLinkedList;
import algodat.sorting.MergeSort;
import algodat.tree.AVLTree;
import algodat.tree.BinarySearchTree;

/**
 * Measures how the library behaves as the input grows and prints CSV, so the Big-O claims in the
 * documentation can be compared with data. Comparison counts and heights are the same on every
 * machine; the times in the last experiment are not.
 */
public final class ComplexityLab {

    private ComplexityLab() {
    }

    /**
     * Runs all experiments. Takes a few seconds.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        System.out.println("experiment,series,input,n,value");
        for (SortingDemo.Input input : SortingDemo.Input.values()) {
            for (int sorter = 0; sorter < SortingDemo.SORTERS.length; sorter++) {
                for (int n = 250; n <= 8000; n *= 2) {
                    row("comparisons", SortingDemo.NAMES[sorter], input.name(), n,
                            SortingDemo.comparisons(sorter, input, n));
                }
            }
        }
        for (int n = 250; n <= 8000; n *= 2) {
            for (SortingDemo.Input input : SortingDemo.Input.values()) {
                BinarySearchTree<Integer> plain = new BinarySearchTree<>();
                AVLTree<Integer> balanced = new AVLTree<>();
                for (int value : SortingDemo.generate(input, n)) {
                    plain.insert(value);
                    balanced.insert(value);
                }
                row("height", "BinarySearchTree", input.name(), n, plain.height());
                row("height", "AVLTree", input.name(), n, balanced.height());
            }
        }
        for (int n = 1000; n <= 32000; n *= 2) {
            row("drain_us", "SinglyLinkedList", "removeLast", n, drainMicros(true, n));
            row("drain_us", "DoublyLinkedList", "removeLast", n, drainMicros(false, n));
        }
    }

    /** Median time of seven runs that empty a list with removeLast. */
    private static long drainMicros(boolean singly, int n) {
        SinglyLinkedList<Long> times = new SinglyLinkedList<>();
        for (int run = 0; run < 7; run++) {
            LinkedList<Integer> list = singly ? new SinglyLinkedList<>() : new DoublyLinkedList<>();
            for (int i = 0; i < n; i++) {
                list.append(i);
            }
            long start = System.nanoTime();
            while (!list.isEmpty()) {
                list.removeLast();
            }
            times.append((System.nanoTime() - start) / 1000);
        }
        MergeSort.sort(times);
        return times.get(3);
    }

    private static void row(String experiment, String series, String input, int n, long value) {
        System.out.println(experiment + "," + series + "," + input + "," + n + "," + value);
    }
}
