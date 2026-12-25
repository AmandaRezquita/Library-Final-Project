[Home](../README.md) | [Linked List](LINKED_LIST.md) | [Sorting](SORTING.md) | [Stack](STACK.md) | [Queue](QUEUE.md) | [Tree](TREE.md) | [Graph](GRAPH.md) | **[ Technical Report ]**

---

# Algodat Technical Report

Amanda Rezquita Jamila (F1D02510103), Informatics Engineering, University of Mataram, 2026

## Executive Summary

Algodat is a Java 17 library of the data structures and algorithms taught in the Algorithms and Data Structures course: linked lists, sorting, stacks, queues, trees and graphs. It was designed around one question: how far can a library go if every part must be built from its own parts? The result is a library in which Dijkstra runs on Algodat's own priority queue, Kruskal sorts with Algodat's own merge sort, and no class in the library uses a collection from `java.util`.

Three results stand out. All four linked lists share a single implementation of their operations, so sorting and every other algorithm works on all of them. Eighteen randomised tests compare the library with trusted references and make 1,110,025 assertions, all of which hold; the same tests also caught all 16 bugs that were planted on purpose. Finally, the Big-O claims are not only stated but measured, and the measurements agree with the theory.

**Table 0.1** Project at a glance

| Item | Detail |
|---|---|
| Library | Algodat, root package `algodat` |
| Author | Amanda Rezquita Jamila (F1D02510103) |
| Course | Algorithms and Data Structures, Semester 3 |
| Lecturer | Heri Wijayanto, S.T., M.T., Ph.D. |
| Platform | Java 17 or newer; a JDK is the only requirement |
| Size | 47 Java types in 8 packages, 4,611 lines including documentation comments |
| External dependencies | None |
| Verification | 160 demo checks, 18 randomised tests, 16 of 16 planted bugs caught |
| Repository | https://github.com/AmandaRezquita/Library-Final-Project |

## I. Introduction

### Why build what Java already has?

Java programmers rarely write a linked list. The Java Collections Framework offers tested implementations, and production code should use them. The price of that comfort is that the mechanics stay invisible: which link changes first when a node is removed, why a search tree can become as slow as a list, or why Dijkstra needs a priority queue at all. Building the structures by hand makes each of these decisions explicit.

### Goals

- Cover the course topics completely, from a single node to minimum spanning trees.
- Let the packages build on one another, the way the topics do in the course.
- Make wrong use fail immediately and with a helpful message.
- Prove correctness with evidence that a reader can reproduce with one command.
- Measure the running costs instead of only quoting them.

### What makes this library different

Table 1.1 summarises the design choices that go beyond a textbook implementation. Each one is explained in the chapter named in the last column.

**Table 1.1** Design choices beyond the textbook version

| Textbook version | Algodat | Chapter |
|---|---|---|
| Each list type repeats its own CRUD code | One template class; a list type supplies three small methods | II |
| Values are `Object` and must be cast | Generics: type errors are found by the compiler | II |
| Sorting works on singly linked lists | Sorting works on all four list types, with any order, and is always stable | IV |
| Priority queue as a sorted chain, O(n) insertion | Binary heap with FIFO ties, O(log n) insertion | III |
| Level-order insertion searches the tree, O(n) | The node number spells the path, O(log n) | V |
| Search tree degenerates on sorted input | AVL tree available with the same methods | V |
| Cycle detection answers yes or no | The cycle itself is returned | VI |

## II. Architecture

### Layers

Figure 2.1 shows the packages. Every arrow points downwards, so there are no circular dependencies and each layer can be understood without the ones above it. For readability, the figure leaves out the arrows from `graph`, `tree` and `demo` to layers that they also reach through others.

```mermaid
flowchart TD
    demo --> oop
    demo --> graph_pkg[graph]
    demo --> tree
    graph_pkg --> sorting
    graph_pkg --> stack
    graph_pkg --> queue
    tree --> stack
    tree --> queue
    sorting --> linkedlist
    stack --> linkedlist
    queue --> linkedlist
```

**Figure 2.1** Package dependencies in Algodat

The rule "no collections from `java.util`" is checked by the build script, not only promised. The library imports `Iterator`, `Comparator`, `Objects`, `Arrays` (to fill arrays) and one exception class; the sorting demo and the test suite additionally use a random number generator.

### One template, four lists

A singly linked list and a circular doubly linked list differ in surprisingly little. Inserting a node means connecting neighbours, and the only open questions are what "connecting" means and what the ends should point to. The abstract class `LinkedList<T>` therefore implements all operations and delegates three decisions to its subclasses. This is the Template Method pattern [4].

**Table 2.1** The three decisions that define a list type

| Method | Singly | Circular singly | Doubly | Circular doubly |
|---|---|---|---|---|
| `newNode` | `Node` | `Node` | `DoubleNode` | `DoubleNode` |
| `link(a, b)` | set `next` | set `next` | set `next` and `prev` | set `next` and `prev` |
| `seal()` | `tail.next = null` | `tail.next = head` | both ends `null` | `link(tail, head)` |

The benefit goes beyond saving code. `DoubleNode` extends `Node`, so an algorithm written for simple forward chains also accepts doubly linked lists. After an algorithm has rearranged the chain, `restoreLinks()` rebuilds the backward links and closes the ring again.

### Contracts and composition

`Stack<T>` and `Queue<T>` are interfaces. Their linked implementations contain a list instead of extending one, so a stack does not accidentally offer `get(5)`. Programs can be written against the interface: the queue demo runs one method on three different queues without change.

### One error policy

Returning `null` or -1 for "something went wrong" pushes the problem to the caller, and it becomes ambiguous as soon as `null` is a legal element. Algodat throws an exception at the point of the mistake instead, and uses the same type for the same kind of mistake in every package.

**Table 2.2** Error policy

| Situation | Exception | Example message |
|---|---|---|
| Reading from an empty structure | `NoSuchElementException` | the queue is empty |
| Position or vertex does not exist | `IndexOutOfBoundsException` | index 4, length 4 |
| Argument makes no sense | `IllegalArgumentException` | operand expected at position 4 |
| Operation does not fit the current state | `IllegalStateException` | the queue is full (capacity 4) |
| Division by zero in an expression | `ArithmeticException` | division by zero |

## III. Linear Structures

### Linked lists

Figure 3.1 shows the four shapes. The lists store their length, so `getLength()` is O(1), and they keep a reference to the tail, so appending is O(1) everywhere.

![The four linked lists and their end conditions](assets/linked-lists.png)

**Figure 3.1** The four linked lists and their end conditions

Backward links pay off at the tail. To remove the last element, a list needs the second-to-last node. A doubly linked list reads it from `tail.prev`; a singly linked list has to walk there from the head. Doubly linked lists also start from the closer end in `get`, `set`, `insert` and `remove`, which limits the walk to n/2 steps. That is still O(n), but with half the worst-case distance.

The rings add `rotate()`, which moves the first element to the end by shifting two references. With it, the classic Josephus problem becomes a few lines: rotate twice, remove, repeat. For seven people and every third one leaving, the demo prints the order 3, 6, 2, 7, 5, 1 and the survivor 4.

### Stack and expressions

`LinkedStack<T>` keeps its top at the head of a singly linked list, so all operations are O(1). Its showcase is `InfixToPostfix`, which implements the shunting-yard algorithm: operands go straight to the output, while operators wait on the stack until an operator of lower priority arrives. The method `trace` prints this process, as in the following table for `(a + b) * c ^ 2`.

```
TOKEN   | STACK (top first) | OUTPUT
(       | (                 |
a       | (                 | a
+       | + (               | a
b       | + (               | a b
)       |                   | a b +
*       | *                 | a b +
c       | *                 | a b + c
^       | ^ *               | a b + c
2       | ^ *               | a b + c 2
(end)   |                   | a b + c 2 ^ *
```

The engine handles two cases that simple versions get wrong. Power is right-associative, so `2 ^ 3 ^ 2` is 512 and not 64. A minus sign can be a prefix, so `3 - -4` is 7 and `-2 ^ 2` is -4, as in mathematics. Malformed input is rejected together with its position: `5 * / 2` produces "operand expected at position 4".

### Queues

Three of the four queues are first in, first out and differ in how they store elements. `LinkedQueue` grows without limit. `DoublyLinkedQueue` can also be used from both ends, which makes the palindrome checker natural: compare front and rear, then move inwards. `CircularArrayQueue` allocates its memory once and wraps around, as shown here for capacity 4 after two removals and one insertion (`*` marks the front):

```
full        |*A | B | C | D |
wrapped     | E | _ |*C | D |
```

`PriorityQueue` is a binary heap. A heap alone does not preserve the arrival order of equal priorities, so each entry carries an arrival number that breaks ties. In the triage demo, two patients with priority 1 are therefore treated in the order in which they arrived.

**Table 3.1** Cost of the linear structures

| Structure | Insert | Remove | Read | Space |
|---|---|---|---|---|
| Singly linked lists | O(1) at both ends | O(1) first, O(n) last | O(n) by index | O(n) |
| Doubly linked lists | O(1) at both ends | O(1) at both ends | O(n), at most n/2 steps | O(n) |
| `LinkedStack` | O(1) | O(1) | O(1) top | O(n) |
| `LinkedQueue`, `DoublyLinkedQueue` | O(1) | O(1) | O(1) front | O(n) |
| `CircularArrayQueue` | O(1) | O(1) | O(1) front | O(capacity) |
| `PriorityQueue` | O(log n) amortised | O(log n) | O(1) next | O(n) |

## IV. Sorting

### Moving nodes, not values

All five algorithms relink existing nodes. No element is copied and no array is allocated. Each class offers `sort(list)` for the natural order and `sort(list, comparator)` for any other. The steps around the algorithm are always the same: open the ring if there is one, sort a plain chain, and let the list repair itself.

### What each algorithm does differently

- BubbleSort remembers where the last swap happened. Everything behind that point is already in place, so the next pass ends there, and sorted input needs a single pass.
- SelectionSort unlinks the smallest node and appends it to the result. The usual array version swaps values and loses stability; moving nodes keeps it.
- InsertionSort compares a new node with the end of the sorted chain first, then with its head. Sorted input therefore needs n - 1 comparisons and reversed input about 2n.
- MergeSort works bottom-up. It merges runs of width 1, 2, 4 and so on, without recursion. On arrays, merging needs O(n) extra memory; on linked lists O(1) is enough.
- QuickSort [5] takes the median of the first, middle and last element as its pivot and splits the chain into smaller, equal and greater nodes. Sorted, reversed and duplicate-heavy inputs are all fast.

**Table 4.1** Properties of the sorting algorithms

| Algorithm | Best | Average | Worst | Extra space | Stable |
|---|---|---|---|---|---|
| `BubbleSort` | O(n) | O(n²) | O(n²) | O(1) | Yes |
| `SelectionSort` | O(n²) | O(n²) | O(n²) | O(1) | Yes |
| `InsertionSort` | O(n) | O(n²) | O(n²) | O(1) | Yes |
| `MergeSort` | O(n log n) | O(n log n) | O(n log n) | O(1) | Yes |
| `QuickSort` | O(n) | O(n log n) | O(n²) | O(log n), worst O(n) | Yes |

Which one should be used? MergeSort is the safe default: it has the best worst case and constant extra space. InsertionSort is the better choice for short or nearly sorted lists. The measurements in Chapter IX support both recommendations.

## V. Trees

### Shared foundation

`LinkedTree<T>` contains what every node-based tree needs: size, height, an ASCII drawing and the four traversals. The traversals use Algodat's stack and queue instead of recursion. This matters because an unbalanced search tree can be as deep as it has nodes, and a recursive walk would then overflow the call stack. The test suite walks a tree with 200,000 levels.

### BinaryTree: the path is in the number

A complete tree is filled level by level. The usual method searches for the first gap with a queue, which visits O(n) nodes. Algodat calculates the position instead. If nodes are numbered from 1 in level order, the binary digits of a node's number, after the leading 1, describe the way from the root: 0 means left and 1 means right. Insertion follows this path in O(log n).

![Finding the position of node 6 from its binary number](assets/binary-path.png)

**Figure 5.1** Finding the position of node 6 from its binary number

### BinarySearchTree

The search tree keeps smaller keys on the left and larger keys on the right and rejects duplicates. Deletion covers three cases: a leaf is removed, a node with one child is replaced by that child, and a node with two children receives the value of its inorder successor, which is then removed from its old place. The method `range(low, high)` lists all keys between two bounds and skips subtrees that cannot contain any.

### AVLTree

If keys arrive in sorted order, a plain search tree becomes a chain. The AVL tree [1] prevents this. It stores the height of every subtree and rotates as soon as two sibling subtrees differ by more than one level. Figure 5.2 shows the most interesting case, in which two rotations are needed. `AVLTree` extends `BinarySearchTree`, so a program can switch by changing one constructor call.

![A left-right double rotation](assets/avl-rotation.png)

**Figure 5.2** A left-right double rotation

The effect is large: after inserting the keys 1 to 1,023 in order, the plain tree has 1,023 levels and the AVL tree has 10.

### HeapTree

The heap stores a complete tree in an `int[]` and is configured as a min-heap or a max-heap. The children of slot i are the slots 2i + 1 and 2i + 2. `buildHeap` uses Floyd's method [3]: it repairs subtrees from the bottom up, and because most subtrees are tiny, the total work is only O(n).

**Table 5.1** Cost of the tree operations

| Operation | `BinaryTree` | `BinarySearchTree` | `AVLTree` | `HeapTree` |
|---|---|---|---|---|
| Insert | O(log n) | O(log n), worst O(n) | O(log n) | O(log n) amortised |
| Search | not offered | O(log n), worst O(n) | O(log n) | not offered |
| Delete | not offered | O(log n), worst O(n) | O(log n) | O(log n), root only |
| Smallest / largest | not offered | O(log n), worst O(n) | O(log n) | O(1), root only |
| Build from n values | O(n log n) | O(n log n), worst O(n²) | O(n log n) | O(n) |
| Traversal | O(n) | O(n) | O(n) | O(n) |

## VI. Graphs

### Representation

A `Graph` keeps one adjacency list per vertex and a separate list in which every edge appears once. The first is what searches need, the second is what Kruskal needs. Two flags in the constructor select directed or undirected and weighted or unweighted. The library refuses mixtures: adding a weight to an unweighted graph throws an exception instead of silently ignoring it. Vertices can carry names, so printed results are readable.

### Traversal and order

Breadth-first search uses `LinkedQueue`, depth-first search uses `LinkedStack`. Topological order follows Kahn's algorithm [6]: repeatedly take a vertex without incoming edges and remove its outgoing ones. If vertices remain at the end, the graph has a cycle, and the error message shows it.

### Cycle detection that shows the cycle

Each vertex is new, active or done. Active vertices lie on the current search path, so meeting one again closes a cycle, and the path itself contains the answer. Undirected graphs need extra care, because every edge can be walked back. Algodat skips the edge to the parent exactly once. A second, parallel edge to the same parent is then recognised as a real cycle, and self-loops are found as well.

### Minimum spanning trees

Kruskal [7] sorts all edges with `MergeSort` and keeps an edge if it connects two separate components. The components are tracked by a disjoint set with path compression and union by rank. Prim [9] grows a tree and always takes the cheapest edge that leaves it, using `PriorityQueue`. If the graph is not connected, both return a spanning forest. Figure 6.1 shows the sample road map: both algorithms choose six roads with a total of 183 km.

![Sample road map of Lombok (rounded distances in km) with its minimum spanning tree](assets/lombok-mst.png)

**Figure 6.1** Sample road map of Lombok (rounded distances in km) with its minimum spanning tree

### Shortest paths

Dijkstra's algorithm [2] relies on the fact that a path never becomes shorter by adding an edge. A negative weight breaks this assumption, so the graph is checked first. When a shorter way to a vertex is found, the vertex is queued again, and the outdated entry is skipped when it appears. In the sample map, the way from Mataram to Sembalun leads over Selong and is 95 km long; the alternative over Senggigi and Senaru would be 124 km.

**Table 6.1** Cost of the graph algorithms

| Algorithm | Time | Extra space | Works on |
|---|---|---|---|
| Breadth-first, depth-first | O(V + E) | O(V) | every graph |
| Topological order | O(V + E) | O(V) | directed, without cycles |
| Cycle detection | O(V + E) | O(V) | every graph |
| Kruskal | O(E log E + V) | O(V + E) | undirected and weighted |
| Prim | O(E log E + V) | O(V + E) | undirected and weighted |
| Dijkstra | O(V + E log E) | O(V + E) | no negative weights |

## VII. Case Study: A Lombok Trip Planner

A library proves itself in use. The program `TripPlannerDemo` is a small trip planner for Lombok that needs all seven library packages. Its places, distances and prices are rounded sample data.

**Table 7.1** How the trip planner uses the library

| Step | Structure or algorithm | Result |
|---|---|---|
| Sort the catalogue by visit duration | `Place` subclasses in a `SinglyLinkedList`, `MergeSort` | Senggigi first, with 90 minutes |
| Find names between S and T | `AVLTree.range` | Selong Belanak, Senggigi |
| Fill 400 minutes, mountains first | `PriorityQueue`, greedy choice | Pergasingan Hill and Senggigi, 70 minutes left |
| Find the road to Sembalun and back | `Dijkstra`, `DoublyLinkedList` | Mataram, Selong, Sembalun and the reverse |
| Order the preparations | `topologicalOrder` | choose date, book homestay, pack bags, start driving |
| Calculate the fuel cost | `InfixToPostfix` | (190 / 38) * 10000 = Rp50,000 |
| Undo the last choice | `LinkedStack` | Senggigi is removed |

Two details show why the choice of structure matters. The route is stored in a doubly linked list because the way back is simply the same list read from the tail. The index is an AVL tree because a catalogue is often entered alphabetically, which is exactly the input that ruins a plain search tree.

## VIII. Testing

### Three levels of evidence

The demos contain 160 checks that compare each printed result with an expected value. They show that the library works on chosen examples. The test suite goes further and looks for examples that nobody thought of.

### Differential testing

Most tests follow one recipe, known as differential testing [8]: perform thousands of random operations on an Algodat structure and on a reference, and compare both after every step. The reference is either a mature `java.util` collection or a slow but obviously correct method, such as trying every possible spanning tree. The random numbers start from a fixed seed, so each run is identical.

**Table 8.1** Results of the test suite

| Area | Compared with | Assertions | Result |
|---|---|---|---|
| Linked lists: CRUD on four types | `ArrayList` | 185,499 | PASS |
| Linked lists: `null` values and guards | expected exceptions | 76 | PASS |
| Sorting: random input, 20 combinations | `List.sort` | 16,000 | PASS |
| Sorting: all 5,040 orders of 7 elements | `List.sort` | 201,600 | PASS |
| QuickSort on 20,000 difficult elements | comparison limit | 6 | PASS |
| Stack | `ArrayDeque` | 39,092 | PASS |
| Expressions: 5,000 random formulas | direct calculation | 5,024 | PASS |
| FIFO and double-ended queues | `ArrayDeque` | 130,937 | PASS |
| Priority queue with ties | `java.util.PriorityQueue` | 95,278 | PASS |
| Binary tree: shape and traversals | array model | 1,501 | PASS |
| Search trees: insert, delete, range | `TreeSet` | 239,964 | PASS |
| AVL height with 100,000 sorted keys | theoretical bound | 4 | PASS |
| Trees with 200,000 levels | no stack overflow | 6 | PASS |
| Heap, both orders | `java.util.PriorityQueue` | 29,085 | PASS |
| Cycle detection on 6,000 graphs | reachability, edge count | 31,164 | PASS |
| Kruskal and Prim | exhaustive search | 9,055 | PASS |
| Dijkstra | Floyd-Warshall | 122,279 | PASS |
| Topological order | definition | 3,455 | PASS |
| **Total** |  | **1,110,025** | **18 of 18** |

### Testing the tests

Tests that always pass prove little. The script `MutationCheck` therefore plants one bug at a time in a copy of the library and expects the test suite to fail. The bugs are small and typical: a ring that is not closed, a `<` instead of `<=`, a wrong wrap-around, a rotation in the wrong direction.

**Table 8.2** Planted bugs, all of them caught

| Package | Planted bugs |
|---|---|
| `linkedlist` | ring not closed; `head.prev` not cleared; length not updated |
| `sorting` | unstable merge; unstable insertion; first element as pivot |
| `stack` | power treated as left-associative |
| `queue` | wrong wrap-around; FIFO order lost among equal priorities |
| `tree` | successor not copied; wrong double rotation; heap root not repaired |
| `graph` | parallel edges ignored; Prim keeps cycles; Dijkstra never improves a distance; vertex released too early |

All 16 planted bugs were caught. This does not prove that the library is free of errors, but it shows that the tests notice small mistakes in every package.

## IX. Measured Performance

Big-O notation predicts how cost grows, not how large it is. The program `ComplexityLab` measures the growth. Comparison counts and tree heights are exact and identical on every computer; only the last experiment measures time.

### Sorting

![Comparisons made by each algorithm. Bubble and selection sort overlap in the first and third panel, bubble and insertion sort in the second](assets/sorting-comparisons.png)

**Figure 9.1** Comparisons made by each algorithm. Bubble and selection sort overlap in the first and third panel, bubble and insertion sort in the second

On these logarithmic axes, the slope shows the complexity class. A simple test confirms it: when n doubles, an O(n²) algorithm should need four times as many comparisons, an O(n log n) algorithm slightly more than twice as many, and an O(n) algorithm exactly twice as many. Table 9.1 shows the measured factors.

**Table 9.1** Comparisons for n = 8,000, and growth factor from n = 4,000 to n = 8,000

| Algorithm | Random | Factor | Sorted | Factor | Reversed | Factor |
|---|---|---|---|---|---|---|
| `BubbleSort` | 31,968,907 | 4.01 | 7,999 | 2.00 | 31,996,000 | 4.00 |
| `SelectionSort` | 31,996,000 | 4.00 | 31,996,000 | 4.00 | 31,996,000 | 4.00 |
| `InsertionSort` | 15,927,226 | 3.97 | 7,999 | 2.00 | 15,998 | 2.00 |
| `MergeSort` | 93,797 | 2.19 | 52,416 | 2.17 | 51,456 | 2.17 |
| `QuickSort` | 132,975 | 2.18 | 111,822 | 2.15 | 115,917 | 2.15 |

The factors match the theory. For random input of 8,000 elements, merge sort needs 341 times fewer comparisons than selection sort. Yet the winner depends on the input: on sorted data, insertion sort and bubble sort beat every O(n log n) algorithm.

### Tree height

![Height of both search trees for sorted and random keys](assets/tree-height.png)

**Figure 9.2** Height of both search trees for sorted and random keys

With sorted keys, the plain tree reaches 8,000 levels and the AVL tree 13. A search for the largest key then needs 8,000 comparisons in one tree and at most 13 in the other. With random keys the difference is much smaller, 27 levels against 15, so a plain search tree is acceptable if the order of the keys is known to be random.

### Removing from the tail

![Time to empty a list with removeLast (median of 7 runs, OpenJDK 21 on Linux)](assets/remove-last.png)

**Figure 9.3** Time to empty a list with removeLast (median of 7 runs, OpenJDK 21 on Linux)

Emptying a singly linked list from the tail costs O(n) per element and O(n²) in total, about 1,283 ms for 32,000 elements. The doubly linked list stays below 1 ms. Its line is uneven because such short times are dominated by the Java runtime, so the exact values should not be over-interpreted; the gap of three orders of magnitude is clear.

## X. Complexity Reference

Table 10.1 collects the costs of all structures and algorithms. V and E are the numbers of vertices and edges.

**Table 10.1** Complexity summary matrix

| Component | Operation | Best | Average | Worst | Extra space |
|---|---|---|---|---|---|
| All lists | `append`, `prepend`, `removeFirst` | O(1) | O(1) | O(1) | O(1) |
| Singly linked lists | `removeLast` | O(1) | O(n) | O(n) | O(1) |
| Doubly linked lists | `removeLast` | O(1) | O(1) | O(1) | O(1) |
| All lists | `get`, `insert`, `remove`, `indexOf` | O(1) | O(n) | O(n) | O(1) |
| `LinkedStack` | `push`, `pop`, `peek` | O(1) | O(1) | O(1) | O(1) |
| `InfixToPostfix` | `toPostfix`, `evaluate` | O(n) | O(n) | O(n) | O(n) |
| FIFO queues | `enqueue`, `dequeue` | O(1) | O(1) | O(1) | O(1) |
| `PriorityQueue` | `enqueue` | O(1) | O(1) | O(log n)\* | O(1) |
| `PriorityQueue` | `dequeue` | O(1) | O(log n) | O(log n) | O(1) |
| `BubbleSort` | `sort` | O(n) | O(n²) | O(n²) | O(1) |
| `SelectionSort` | `sort` | O(n²) | O(n²) | O(n²) | O(1) |
| `InsertionSort` | `sort` | O(n) | O(n²) | O(n²) | O(1) |
| `MergeSort` | `sort` | O(n log n) | O(n log n) | O(n log n) | O(1) |
| `QuickSort` | `sort` | O(n) | O(n log n) | O(n²) | O(log n) to O(n) |
| `BinaryTree` | `insert` | O(log n) | O(log n) | O(log n) | O(1) |
| `BinarySearchTree` | `search`, `insert`, `delete` | O(1) | O(log n) | O(n) | O(1) |
| `AVLTree` | `search` | O(1) | O(log n) | O(log n) | O(1) |
| `AVLTree` | `insert`, `delete` | O(log n) | O(log n) | O(log n) | O(log n) |
| `HeapTree` | `insert` | O(1) | O(1) | O(log n)\* | O(1) |
| `HeapTree` | `extractRoot` | O(1) | O(log n) | O(log n) | O(1) |
| `HeapTree` | `buildHeap` | O(n) | O(n) | O(n) | O(n) |
| Node-based trees | traversals | O(n) | O(n) | O(n) | O(n) |
| `GraphTraversal` | `breadthFirst`, `depthFirst` | O(V) | O(V + E) | O(V + E) | O(V) |
| `CycleDetection` | `findCycle` | O(V) | O(V + E) | O(V + E) | O(V) |
| `MST` | `kruskal`, `prim` | O(V + E) | O(V + E log E) | O(V + E log E) | O(V + E) |
| `Dijkstra` | `shortestPaths` | O(V + E) | O(V + E log E) | O(V + E log E) | O(V + E) |

\* Amortised. A single insertion that has to enlarge the array costs O(n), but this happens so rarely that the average over many insertions is not affected.

## XI. Build and Packaging

A JDK is enough. The recommended way is one command, which works the same on Windows, macOS and Linux:

```
java scripts/Verify.java
```

It compiles the library with every compiler warning enabled and treated as an error, runs the tests, creates `out/algodat.jar`, runs all demos from that JAR, and finally checks the documentation for broken links, the project for stray `.class` files and the source for forbidden collections. The individual steps can also be run by hand.

**Linux and macOS**

```
rm -rf out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out algodat.demo.AllDemos
jar cf out/algodat.jar -C out .
java -cp out/algodat.jar algodat.demo.TreeDemo
```

**Windows PowerShell**

```
Remove-Item out -Recurse -Force -ErrorAction SilentlyContinue
$files = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d out $files
java -cp out algodat.demo.AllDemos
jar cf out/algodat.jar -C out .
java -cp out/algodat.jar algodat.demo.TreeDemo
```

Deleting `out` first matters: otherwise, a second build could pack classes that no longer exist in the source.

**Table 11.1** Result of the final verification

| Check | Result |
|---|---|
| Compile the library (`-Xlint:all -Xdoclint -Werror`) | 0 errors, 0 warnings |
| Test suite | 18 of 18 tests, 1,110,025 assertions |
| All demos, run from the JAR | 160 of 160 checks |
| Relative documentation links | 0 broken |
| Stray `.class` files | 0 |
| Library files that use a `java.util` collection | 0 |

The code was compiled for Java 17 with the option `--release 17` and executed on OpenJDK 21. A GitHub Actions workflow is included that repeats the verification with Java 17 and 21 on Linux and Windows after each push.

## XII. Limitations and Future Work

The following limits are known and were accepted to keep the library compact.

- Iterators do not detect that a list was changed during a loop. A modification counter would allow them to fail immediately, as in `java.util`.
- `QuickSort` can still be forced into O(n²) by input that is constructed against the median-of-three pivot. Switching to merge sort at a certain depth would remove this case.
- `HeapTree` stores `int` values, as the assignment requires. For other types, `PriorityQueue` is available.
- Dijkstra does not accept negative weights. The Bellman-Ford algorithm would be the natural addition.
- The structures are not safe for use by several threads at once.
- Graphs have a fixed number of vertices, and edges cannot be removed.

Beyond these points, a hash table is the most obvious missing structure. It could reuse `SinglyLinkedList` for its buckets.

## XIII. Conclusion

Algodat covers the course from a single node to shortest paths, and each layer is built on the one below it. This constraint turned out to be the best teacher. A slow priority queue is a detail in an exercise, but it becomes a real problem once Dijkstra depends on it. A forgotten backward link stays invisible until someone sorts a ring and walks it in reverse.

The second lesson concerns evidence. Example programs show that code can work; random comparison with a trusted reference shows that it keeps working in situations nobody planned for, and planted bugs show that the tests would notice if it did not. Together with the measurements, they turn the claims in this report into statements that a reader can check with a single command.

## References

1. Adelson-Velsky, G. M., & Landis, E. M. (1962). An algorithm for the organization of information. Soviet Mathematics Doklady, 3, 1259-1263.
2. Dijkstra, E. W. (1959). A note on two problems in connexion with graphs. Numerische Mathematik, 1, 269-271.
3. Floyd, R. W. (1964). Algorithm 245: Treesort 3. Communications of the ACM, 7(12), 701.
4. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). Design Patterns: Elements of Reusable Object-Oriented Software. Addison-Wesley.
5. Hoare, C. A. R. (1962). Quicksort. The Computer Journal, 5(1), 10-16.
6. Kahn, A. B. (1962). Topological sorting of large networks. Communications of the ACM, 5(11), 558-562.
7. Kruskal, J. B. (1956). On the shortest spanning subtree of a graph and the traveling salesman problem. Proceedings of the American Mathematical Society, 7(1), 48-50.
8. McKeeman, W. M. (1998). Differential testing for software. Digital Technical Journal, 10(1), 100-107.
9. Prim, R. C. (1957). Shortest connection networks and some generalizations. Bell System Technical Journal, 36(6), 1389-1401.

## API Reference

The complete API is documented per module: [Linked List](LINKED_LIST.md), [Sorting](SORTING.md), [Stack](STACK.md), [Queue](QUEUE.md), [Tree](TREE.md), [Graph](GRAPH.md).

---

[Prev: Graph](GRAPH.md) | [Home](../README.md) | [Next: Home](../README.md)
