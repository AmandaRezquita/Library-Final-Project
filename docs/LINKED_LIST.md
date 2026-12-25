[Home](../README.md) | **[ Linked List ]** | [Sorting](SORTING.md) | [Stack](STACK.md) | [Queue](QUEUE.md) | [Tree](TREE.md) | [Graph](GRAPH.md) | [Technical Report](TECHNICAL_REPORT.md)

---

# Linked List

`algodat.linkedlist`

Four linked lists share one abstract class. `LinkedList<T>` contains every CRUD operation once; a concrete list only decides which node it uses, how two nodes are connected and what the two ends point to. The sample payload classes in `algodat.oop` are documented at the end of this page.

![The four list shapes](assets/linked-lists.png)

## Overview

| Class | Role |
|---|---|
| `Node<T>` | Value plus `next` |
| `DoubleNode<T>` | A `Node<T>` that also has `prev`; refuses to be linked to a plain `Node` |
| `LinkedList<T>` | Abstract base: all operations, iteration, node-level access for other packages |
| `SinglyLinkedList<T>` | Ends with `null`; least memory per element |
| `CircularSinglyLinkedList<T>` | Ring with `tail.next == head`; adds `rotate()` |
| `DoublyLinkedList<T>` | Links in both directions; O(1) at both ends |
| `CircularDoublyLinkedList<T>` | Ring with `tail.next == head` and `head.prev == tail` |

## API Reference

### LinkedList&lt;T&gt; (inherited by all four lists)

| Signature | Description |
|---|---|
| `void append(T value)` | Adds at the end |
| `void prepend(T value)` | Adds at the front |
| `void insert(int index, T value)` | Adds so that the value ends up at `index` (0 to length) |
| `T get(int index)` | Reads one element |
| `T set(int index, T value)` | Replaces one element and returns the old one |
| `T removeFirst()` | Removes and returns the first element |
| `T removeLast()` | Removes and returns the last element |
| `T remove(int index)` | Removes and returns one element |
| `boolean removeValue(T value)` | Removes the first match; reports whether there was one |
| `int indexOf(T value)` | First matching index, or -1; `null` is a legal value |
| `boolean contains(T value)` | Membership test |
| `void reverse()` | Reverses the links in place |
| `void clear()` | Empties the list |
| `int getLength()` | Number of elements |
| `boolean isEmpty()` | Whether the list has no elements |
| `Iterator<T> iterator()` | Enables `for (T item : list)`; stops after one round on rings |
| `void printList()` | Prints the list |
| `boolean verifyInvariant()` | Walks the list and checks links, ends and length |
| `Node<T> getHead()` | First node, or `null` |
| `Node<T> getTail()` | Last node, or `null` |
| `void setHead(Node<T> head)` | Replaces the first node; used by `algodat.sorting` |
| `void setTail(Node<T> tail)` | Replaces the last node |
| `void restoreLinks()` | Rebuilds length, tail, back-links and ring after relinking nodes from outside |

### Additions of the concrete lists

| Signature | Description |
|---|---|
| `static SinglyLinkedList<T> of(T... values)` | Creates a filled list; every concrete list has its own `of` |
| `void rotate()` | Rings only: moves the first element to the end in O(1) |
| `void printReverse()` | Doubly linked lists only: prints from tail to head by following `prev` |
| `String toReverseString()` | Doubly linked lists only: the text that `printReverse()` prints |

### Node&lt;T&gt; and DoubleNode&lt;T&gt;

| Signature | Description |
|---|---|
| `T getData()` | Reads the value |
| `void setData(T data)` | Replaces the value |
| `Node<T> getNext()` | Following node |
| `void setNext(Node<T> next)` | Changes the following node |
| `DoubleNode<T> getPrev()` | Preceding node (`DoubleNode` only) |
| `void setPrev(DoubleNode<T> prev)` | Changes the preceding node (`DoubleNode` only) |

## Time and Space Complexity

| Operation | Singly | Circular singly | Doubly | Circular doubly |
|---|---|---|---|---|
| append, prepend | O(1) | O(1) | O(1) | O(1) |
| removeFirst | O(1) | O(1) | O(1) | O(1) |
| removeLast | O(n) | O(n) | O(1) | O(1) |
| get, set, insert, remove | O(n) | O(n) | O(n), at most n/2 steps | O(n), at most n/2 steps |
| indexOf, contains | O(n) | O(n) | O(n) | O(n) |
| reverse | O(n) | O(n) | O(n) | O(n) |
| rotate | not offered | O(1) | not offered | O(1) |
| Space | O(n) | O(n) | O(n) | O(n) |

**Error policy.** Reading from an empty list throws `NoSuchElementException`; an invalid index throws `IndexOutOfBoundsException`. A stored `null` can therefore never be confused with "nothing there".

## Usage Example

```java
import algodat.linkedlist.CircularDoublyLinkedList;
import algodat.linkedlist.SinglyLinkedList;

SinglyLinkedList<String> towns = SinglyLinkedList.of("Praya", "Selong");
towns.prepend("Mataram");
towns.insert(2, "Kuta");
towns.printList();                       // [Mataram -> Praya -> Kuta -> Selong]
String removed = towns.remove(2);        // "Kuta"

CircularDoublyLinkedList<Integer> ring = CircularDoublyLinkedList.of(1, 2, 3);
ring.rotate();
ring.printList();                        // ( 2 <-> 3 <-> 1 <-> ^2 )
ring.printReverse();                     // ( 1 <-> 3 <-> 2 <-> ^1 )
boolean intact = ring.verifyInvariant(); // true
```

## Sample model: algodat.oop

| Type | Role |
|---|---|
| `abstract class Place` | Name and visit duration; ordered by name; declares `describe()` |
| `class Beach extends Place` | Adds `isSurfSpot()` |
| `class Mountain extends Place` | Adds `getElevationMeters()` |

## Run the Demo

```
java -cp out algodat.demo.LinkedListDemo
```

Compile first; see [Quick Start](../README.md#quick-start).

---

[Prev: Home](../README.md) | [Home](../README.md) | [Next: Sorting](SORTING.md)
