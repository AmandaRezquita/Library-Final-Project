[Home](../README.md) | [Linked List](LINKED_LIST.md) | [Sorting](SORTING.md) | [Stack](STACK.md) | **[ Queue ]** | [Tree](TREE.md) | [Graph](GRAPH.md) | [Technical Report](TECHNICAL_REPORT.md)

---

# Queue

`algodat.queue`

One queue interface with four implementations: linked, double-ended, fixed-size ring buffer and priority queue.

## Overview

| Type | Role |
|---|---|
| `Queue<T>` | Interface (ADT) |
| `LinkedQueue<T>` | Unbounded FIFO over `SinglyLinkedList<T>` |
| `DoublyLinkedQueue<T>` | FIFO that can also be used at both ends, over `DoublyLinkedList<T>` |
| `CircularArrayQueue<T>` | Fixed capacity; reuses slots by wrapping indexes |
| `PriorityNode<T>` | Value, priority and arrival number |
| `PriorityQueue<T>` | Binary min-heap; lower number first, FIFO among equals |

## API Reference

### Queue&lt;T&gt;, implemented by all four

| Signature | Description |
|---|---|
| `void enqueue(T value)` | Adds a value (`PriorityQueue`: with priority 0) |
| `T dequeue()` | Removes and returns the next value |
| `T peek()` | Reads the next value |
| `int size()` | Number of values |
| `boolean isEmpty()` | Whether nothing is stored |
| `void clear()` | Removes everything |
| `void printQueue()` | Prints the content |

### DoublyLinkedQueue&lt;T&gt;

| Signature | Description |
|---|---|
| `void enqueueFront(T value)` | Adds at the front |
| `T dequeueRear()` | Removes and returns the rear value |
| `T peekRear()` | Reads the rear value |

### CircularArrayQueue&lt;T&gt;

| Signature | Description |
|---|---|
| `CircularArrayQueue(int capacity)` | Creates a buffer with a positive capacity |
| `boolean offer(T value)` | Adds only if there is room; `enqueue` throws `IllegalStateException` instead |
| `boolean isFull()` | Whether every slot is used |
| `int getCapacity()` | Maximum number of values |
| `String toSlotString()` | Shows the physical array, with `*` at the front |

### PriorityQueue&lt;T&gt; and PriorityNode&lt;T&gt;

| Signature | Description |
|---|---|
| `void enqueue(T value, double priority)` | Adds with a priority |
| `PriorityNode<T> dequeueNode()` | Removes the next entry and keeps its priority |
| `double peekPriority()` | Priority of the next value |
| `T getData()` | Value of a `PriorityNode` |
| `double getPriority()` | Priority of a `PriorityNode` |

## Time and Space Complexity

| Class | enqueue | dequeue | peek | Space |
|---|---|---|---|---|
| LinkedQueue | O(1) | O(1) | O(1) | O(n) |
| DoublyLinkedQueue | O(1) at both ends | O(1) at both ends | O(1) | O(n) |
| CircularArrayQueue | O(1) | O(1) | O(1) | O(capacity) |
| PriorityQueue | O(log n) amortised | O(log n) | O(1) | O(n) |

**Why a heap.** A priority queue on a sorted chain must search for the insertion point, which is O(n). The heap needs O(log n), and Prim and Dijkstra benefit directly because they run on this class.

## Usage Example

```java
import algodat.queue.CircularArrayQueue;
import algodat.queue.PriorityQueue;

PriorityQueue<String> tasks = new PriorityQueue<>();
tasks.enqueue("write report", 2);
tasks.enqueue("fix crash", 1);
tasks.enqueue("security patch", 1);
String first = tasks.dequeue();              // "fix crash"
String second = tasks.dequeue();             // "security patch" (same priority, arrived later)

CircularArrayQueue<Integer> buffer = new CircularArrayQueue<>(3);
buffer.enqueue(10);
buffer.enqueue(20);
buffer.dequeue();
buffer.enqueue(30);
buffer.enqueue(40);                          // wraps to slot 0
System.out.println(buffer.toSlotString());   // | 40 |*20 | 30 |
```

## Run the Demo

```
java -cp out algodat.demo.QueueDemo
```

Compile first; see [Quick Start](../README.md#quick-start).

---

[Prev: Stack](STACK.md) | [Home](../README.md) | [Next: Tree](TREE.md)
