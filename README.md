**[ Home ]** | [Linked List](docs/LINKED_LIST.md) | [Sorting](docs/SORTING.md) | [Stack](docs/STACK.md) | [Queue](docs/QUEUE.md) | [Tree](docs/TREE.md) | [Graph](docs/GRAPH.md) | [Technical Report](docs/TECHNICAL_REPORT.md)

---

# Library Final Project

![Java 17+](https://img.shields.io/badge/Java-17%2B-257de0) ![Dependencies: none](https://img.shields.io/badge/dependencies-none-008a17) [![verify](https://github.com/AmandaRezquita/Library-Final-Project/actions/workflows/verify.yml/badge.svg)](https://github.com/AmandaRezquita/Library-Final-Project/actions/workflows/verify.yml)

**Algodat** is a Java 17 library of data structures and algorithms in which every part is built from its own parts. Dijkstra runs on Algodat's priority queue, Kruskal sorts with Algodat's merge sort, and no library class uses a collection from `java.util`.

![Package dependencies](docs/assets/architecture.png)

- **One template, four lists.** All CRUD code exists once; each list type adds three small methods.
- **Every sort works on every list**, in any order, and is stable.
- **Balanced when it matters.** An AVL tree is a drop-in replacement for the plain search tree.
- **Algorithms that explain themselves.** Cycle detection returns the cycle, the expression engine prints its steps, trees draw themselves.
- **Tested against references.** 18 randomised tests with 1,110,025 assertions, which also catch 16 of 16 planted bugs.

## Module Index

| Package | Main types | Documentation | Demo |
|---|---|---|---|
| `algodat.linkedlist` | `Node`, `DoubleNode`, `LinkedList`, `SinglyLinkedList`, `CircularSinglyLinkedList`, `DoublyLinkedList`, `CircularDoublyLinkedList` | [Linked List](docs/LINKED_LIST.md) | `LinkedListDemo` |
| `algodat.sorting` | `BubbleSort`, `SelectionSort`, `InsertionSort`, `MergeSort`, `QuickSort` | [Sorting](docs/SORTING.md) | `SortingDemo` |
| `algodat.stack` | `Stack`, `LinkedStack`, `InfixToPostfix` | [Stack](docs/STACK.md) | `StackDemo` |
| `algodat.queue` | `Queue`, `LinkedQueue`, `DoublyLinkedQueue`, `CircularArrayQueue`, `PriorityNode`, `PriorityQueue` | [Queue](docs/QUEUE.md) | `QueueDemo` |
| `algodat.tree` | `TreeNode`, `LinkedTree`, `BinaryTree`, `BinarySearchTree`, `AVLTree`, `HeapTree` | [Tree](docs/TREE.md) | `TreeDemo` |
| `algodat.graph` | `Edge`, `Graph`, `GraphTraversal`, `CycleDetection`, `MST`, `Dijkstra` | [Graph](docs/GRAPH.md) | `GraphDemo` |
| `algodat.oop` | `Place`, `Beach`, `Mountain` | [Linked List](docs/LINKED_LIST.md#sample-model-algodatoop) | `LinkedListDemo` |
| `algodat.demo` | `AllDemos`, `ComplexityLab` | [Technical Report](docs/TECHNICAL_REPORT.md) | `TripPlannerDemo` |

## Quick Start

You need a JDK, version 17 or newer. This one command compiles, tests, packages and checks everything:

```
java scripts/Verify.java
```

### Step by step in PowerShell

```powershell
Remove-Item out -Recurse -Force -ErrorAction SilentlyContinue
$files = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d out $files
java -cp out algodat.demo.AllDemos                     # all demos
java -cp out algodat.demo.GraphDemo                    # a single demo
jar cf out/algodat.jar -C out .
java -cp out/algodat.jar algodat.demo.AllDemos         # run from the JAR
```

### Step by step in Bash

```bash
rm -rf out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out algodat.demo.AllDemos                     # all demos
java -cp out algodat.demo.GraphDemo                    # a single demo
jar cf out/algodat.jar -C out .
java -cp out/algodat.jar algodat.demo.AllDemos         # run from the JAR
```

### More

```
java -cp out algodat.demo.TripPlannerDemo    # small application that uses all packages
java -cp out algodat.demo.ComplexityLab      # measurements behind the charts, as CSV
java scripts/MutationCheck.java              # plants 16 bugs and checks that the tests catch them
```

## A First Taste

```java
Graph roads = new Graph(3, false, true);
roads.addEdge(0, 1, 28);
roads.addEdge(1, 2, 30);
roads.addEdge(0, 2, 50);

System.out.println(Dijkstra.shortestPaths(roads, 0).pathTo(2));   // [0 -> 2]
System.out.println(MST.totalWeight(MST.prim(roads)));             // 58.0
System.out.println(CycleDetection.findCycle(roads));              // [0 -> 1 -> 2 -> 0]
```

## Project Structure

```
Library-Final-Project/
├── .github/
│   └── workflows/
│       └── verify.yml
├── docs/
│   ├── assets/
│   │   ├── architecture.png
│   │   ├── avl-rotation.png
│   │   ├── binary-path.png
│   │   ├── linked-lists.png
│   │   ├── lombok-mst.png
│   │   ├── remove-last.png
│   │   ├── sorting-comparisons.png
│   │   └── tree-height.png
│   ├── GRAPH.md
│   ├── LINKED_LIST.md
│   ├── QUEUE.md
│   ├── SORTING.md
│   ├── STACK.md
│   ├── TECHNICAL_REPORT.md
│   └── TREE.md
├── scripts/
│   ├── MutationCheck.java
│   └── Verify.java
├── src/
│   └── algodat/
│       ├── demo/
│       │   ├── AllDemos.java
│       │   ├── Check.java
│       │   ├── ComplexityLab.java
│       │   ├── GraphDemo.java
│       │   ├── LinkedListDemo.java
│       │   ├── QueueDemo.java
│       │   ├── SortingDemo.java
│       │   ├── StackDemo.java
│       │   ├── TreeDemo.java
│       │   ├── TripPlannerDemo.java
│       │   └── package-info.java
│       ├── graph/
│       │   ├── CycleDetection.java
│       │   ├── Dijkstra.java
│       │   ├── Edge.java
│       │   ├── Graph.java
│       │   ├── GraphTraversal.java
│       │   ├── MST.java
│       │   └── package-info.java
│       ├── linkedlist/
│       │   ├── CircularDoublyLinkedList.java
│       │   ├── CircularSinglyLinkedList.java
│       │   ├── DoubleNode.java
│       │   ├── DoublyLinkedList.java
│       │   ├── LinkedList.java
│       │   ├── Node.java
│       │   ├── SinglyLinkedList.java
│       │   └── package-info.java
│       ├── oop/
│       │   ├── Beach.java
│       │   ├── Mountain.java
│       │   ├── Place.java
│       │   └── package-info.java
│       ├── queue/
│       │   ├── CircularArrayQueue.java
│       │   ├── DoublyLinkedQueue.java
│       │   ├── LinkedQueue.java
│       │   ├── PriorityNode.java
│       │   ├── PriorityQueue.java
│       │   ├── Queue.java
│       │   └── package-info.java
│       ├── sorting/
│       │   ├── BubbleSort.java
│       │   ├── Chain.java
│       │   ├── InsertionSort.java
│       │   ├── MergeSort.java
│       │   ├── QuickSort.java
│       │   ├── SelectionSort.java
│       │   └── package-info.java
│       ├── stack/
│       │   ├── InfixToPostfix.java
│       │   ├── LinkedStack.java
│       │   ├── Stack.java
│       │   └── package-info.java
│       └── tree/
│           ├── AVLTree.java
│           ├── BinarySearchTree.java
│           ├── BinaryTree.java
│           ├── HeapTree.java
│           ├── LinkedTree.java
│           ├── TreeNode.java
│           └── package-info.java
├── test/
│   └── algodat/
│       └── test/
│           └── TestSuite.java
├── .gitignore
└── README.md
```

## Author

Amanda Rezquita Jamila (F1D02510103)
Informatics Engineering, Faculty of Engineering, University of Mataram

---

[Prev: Technical Report](docs/TECHNICAL_REPORT.md) | [Home](README.md) | [Next: Linked List](docs/LINKED_LIST.md)
