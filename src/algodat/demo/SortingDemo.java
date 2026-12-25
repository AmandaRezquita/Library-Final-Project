package algodat.demo;

import algodat.linkedlist.CircularDoublyLinkedList;
import algodat.linkedlist.LinkedList;
import algodat.linkedlist.SinglyLinkedList;
import algodat.oop.Beach;
import algodat.oop.Mountain;
import algodat.oop.Place;
import algodat.sorting.BubbleSort;
import algodat.sorting.InsertionSort;
import algodat.sorting.MergeSort;
import algodat.sorting.QuickSort;
import algodat.sorting.SelectionSort;
import java.util.Comparator;

/** Demonstrates the five sorting algorithms and counts the comparisons each one makes. */
public final class SortingDemo {

    /** The common shape of all five {@code sort} methods. */
    interface Sorter {
        <T> void sort(LinkedList<T> list, Comparator<? super T> order);
    }

    /** Names of the algorithms, in the order of {@link #SORTERS}. */
    static final String[] NAMES = {"BubbleSort", "SelectionSort", "InsertionSort", "MergeSort", "QuickSort"};
    static final Sorter[] SORTERS = {
        BubbleSort::sort, SelectionSort::sort, InsertionSort::sort, MergeSort::sort, QuickSort::sort
    };

    private SortingDemo() {
    }

    /**
     * Runs only this demo.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        run();
        Check.finish();
    }


    static void run() {
        Check.title("SORTING - five algorithms that move nodes, not values");
        Check.section("Same input, five algorithms");
        for (int i = 0; i < SORTERS.length; i++) {
            SinglyLinkedList<Integer> list = SinglyLinkedList.of(42, 7, 19, 7, 88, -3, 61);
            SORTERS[i].sort(list, Comparator.<Integer>naturalOrder());
            Check.that(NAMES[i], list, "[-3 -> 7 -> 7 -> 19 -> 42 -> 61 -> 88]");
        }

        Check.section("A doubly linked ring keeps every link after sorting");
        CircularDoublyLinkedList<String> ring = CircularDoublyLinkedList.of("Sasak", "Bima", "Dompu", "Sumbawa");
        QuickSort.sort(ring);
        Check.that("ring", ring, "( Bima <-> Dompu <-> Sasak <-> Sumbawa <-> ^Bima )");
        Check.that("backwards", ring.toReverseString(), "( Sumbawa <-> Sasak <-> Dompu <-> Bima <-> ^Sumbawa )");
        Check.that("links are intact", ring.verifyInvariant());

        Check.section("Custom order: longest visit first");
        SinglyLinkedList<Place> places = SinglyLinkedList.of(new Beach("Senggigi", 90, true),
                new Mountain("Rinjani", 2880, 3726), new Beach("Tanjung Aan", 120, false));
        MergeSort.sort(places, Comparator.comparingInt(Place::getVisitMinutes).reversed());
        Check.that("places", places, "[Rinjani -> Tanjung Aan -> Senggigi]");

        Check.section("Stability: words with equal length keep their input order");
        for (int i = 0; i < SORTERS.length; i++) {
            SinglyLinkedList<String> words = SinglyLinkedList.of("tree", "map", "node", "set", "heap", "run");
            SORTERS[i].sort(words, Comparator.comparingInt(String::length));
            Check.that(NAMES[i], words, "[map -> set -> run -> tree -> node -> heap]");
        }

        Check.section("Comparisons needed for 1,000 elements");
        System.out.printf("  %-15s %10s %10s %10s%n", "", "random", "sorted", "reversed");
        for (int i = 0; i < SORTERS.length; i++) {
            System.out.printf("  %-15s %10d %10d %10d%n", NAMES[i], comparisons(i, Input.RANDOM, 1000),
                    comparisons(i, Input.SORTED, 1000), comparisons(i, Input.REVERSED, 1000));
        }
        Check.that("BubbleSort on sorted input makes n - 1 comparisons",
                comparisons(0, Input.SORTED, 1000), 999);
        Check.that("SelectionSort always makes n(n - 1) / 2 comparisons",
                comparisons(1, Input.RANDOM, 1000), 499500);
        Check.that("QuickSort has no quadratic trap on sorted input",
                comparisons(4, Input.SORTED, 1000) < 20000);
    }

    /** Arrangement of generated test data. */
    enum Input { RANDOM, SORTED, REVERSED }

    static SinglyLinkedList<Integer> generate(Input input, int n) {
        java.util.Random random = new java.util.Random(2026);
        SinglyLinkedList<Integer> list = new SinglyLinkedList<>();
        for (int i = 0; i < n; i++) {
            list.append(switch (input) {
                case RANDOM -> random.nextInt();
                case SORTED -> i;
                case REVERSED -> n - i;
            });
        }
        return list;
    }

    /** Sorts generated data with a comparator that counts its calls. */
    static long comparisons(int sorter, Input input, int n) {
        long[] calls = new long[1];
        SORTERS[sorter].sort(generate(input, n), (Integer a, Integer b) -> {
            calls[0]++;
            return a.compareTo(b);
        });
        return calls[0];
    }
}
