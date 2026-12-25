[Home](../README.md) | [Linked List](LINKED_LIST.md) | **[ Sorting ]** | [Stack](STACK.md) | [Queue](QUEUE.md) | [Tree](TREE.md) | [Graph](GRAPH.md) | [Technical Report](TECHNICAL_REPORT.md)

---

# Sorting

`algodat.sorting`

Five algorithms with the same two methods. They move nodes instead of copying values, work on all four list types, and all of them are stable: equal elements keep their order.

![Comparisons made by each algorithm (both axes logarithmic)](assets/sorting-comparisons.png)

## Overview

| Class | Idea |
|---|---|
| `BubbleSort` | Swap neighbours; stop each pass at the last swap of the previous one |
| `SelectionSort` | Move the smallest remaining node to the result |
| `InsertionSort` | Insert each node into a sorted chain, checking its end first |
| `MergeSort` | Merge runs of width 1, 2, 4, ... without recursion |
| `QuickSort` | Median-of-three pivot and three-way partition |

## API Reference

### Every sorting class

| Signature | Description |
|---|---|
| `static void sort(LinkedList<T> list)` | Sorts by natural order; `T` must be `Comparable` |
| `static void sort(LinkedList<T> list, Comparator<? super T> order)` | Sorts by any order |

## Time and Space Complexity

| Algorithm | Best | Average | Worst | Extra space | Stable |
|---|---|---|---|---|---|
| BubbleSort | O(n) | O(n²) | O(n²) | O(1) | Yes |
| SelectionSort | O(n²) | O(n²) | O(n²) | O(1) | Yes |
| InsertionSort | O(n) | O(n²) | O(n²) | O(1) | Yes |
| MergeSort | O(n log n) | O(n log n) | O(n log n) | O(1) | Yes |
| QuickSort | O(n) | O(n log n) | O(n²) | O(log n), worst O(n) | Yes |

**How a list is handed over and back.** A package-private helper cuts the list open (`tail.next = null`), the algorithm rearranges the chain, and `setHead` followed by `restoreLinks()` gives it back. The list itself then repairs its tail, back-links and ring, so no algorithm needs special code for circular or doubly linked lists.

**Best and worst cases.** QuickSort needs O(n) when all elements are equal. Sorted and reversed input cost O(n log n) thanks to the median-of-three pivot; only specially constructed input can still reach O(n²).

## Usage Example

```java
import algodat.linkedlist.CircularDoublyLinkedList;
import algodat.linkedlist.SinglyLinkedList;
import algodat.sorting.MergeSort;
import algodat.sorting.QuickSort;
import java.util.Comparator;

SinglyLinkedList<Integer> scores = SinglyLinkedList.of(78, 95, 61, 88);
MergeSort.sort(scores);
scores.printList();                      // [61 -> 78 -> 88 -> 95]
MergeSort.sort(scores, Comparator.reverseOrder());
scores.printList();                      // [95 -> 88 -> 78 -> 61]

CircularDoublyLinkedList<String> ring = CircularDoublyLinkedList.of("Sumbawa", "Bima", "Dompu");
QuickSort.sort(ring);
ring.printList();                        // ( Bima <-> Dompu <-> Sumbawa <-> ^Bima )
```

## Run the Demo

```
java -cp out algodat.demo.SortingDemo
```

Compile first; see [Quick Start](../README.md#quick-start).

---

[Prev: Linked List](LINKED_LIST.md) | [Home](../README.md) | [Next: Stack](STACK.md)
