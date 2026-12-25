[Home](../README.md) | [Linked List](LINKED_LIST.md) | [Sorting](SORTING.md) | [Stack](STACK.md) | [Queue](QUEUE.md) | **[ Tree ]** | [Graph](GRAPH.md) | [Technical Report](TECHNICAL_REPORT.md)

---

# Tree

`algodat.tree`

Three node-based trees that share size, height, drawing and four iterative traversals, plus an array-based heap.

![An AVL double rotation](assets/avl-rotation.png)

## Overview

| Class | Role |
|---|---|
| `TreeNode<T>` | Value with left and right child |
| `LinkedTree<T>` | Abstract base: traversals, height, `render()` |
| `BinaryTree<T>` | Complete tree filled in level order |
| `BinarySearchTree<T>` | Ordered tree with search, delete and range queries |
| `AVLTree<T>` | Search tree that rebalances itself after every change |
| `HeapTree` | Min-heap or max-heap in a growing `int[]` |

## API Reference

### LinkedTree&lt;T&gt; (inherited by the three node-based trees)

| Signature | Description |
|---|---|
| `boolean insert(T value)` | Adds a value; search trees return `false` for duplicates |
| `SinglyLinkedList<T> preorder()` | Root, left, right |
| `SinglyLinkedList<T> inorder()` | Left, root, right |
| `SinglyLinkedList<T> postorder()` | Left, right, root |
| `SinglyLinkedList<T> levelOrder()` | Level by level |
| `void printPreorder()` | Prints one traversal; also `printInorder()`, `printPostorder()`, `printLevelOrder()` |
| `String render()` | ASCII drawing of the tree |
| `int height()` | Number of levels; 0 when empty |
| `int size()` | Number of values |
| `boolean isEmpty()` | Whether the tree is empty |
| `void clear()` | Removes everything |
| `TreeNode<T> getRoot()` | Root node, or `null` |

### BinarySearchTree&lt;T&gt; and AVLTree&lt;T&gt;

| Signature | Description |
|---|---|
| `boolean search(T value)` | Membership test |
| `T findMin()` | Smallest value |
| `T findMax()` | Largest value |
| `boolean delete(T value)` | Handles leaf, one child and two children (inorder successor) |
| `SinglyLinkedList<T> range(T low, T high)` | All values between two bounds, ascending |
| `boolean verifyInvariant()` | Checks order; in `AVLTree` also the balance |

### HeapTree

| Signature | Description |
|---|---|
| `HeapTree(HeapTree.Order order)` | `Order.MIN` (default) or `Order.MAX` |
| `void insert(int value)` | Adds and sifts up; doubles the array when full |
| `int peek()` | Reads the root |
| `int extractRoot()` | Removes the root and sifts down |
| `void buildHeap(int[] values)` | Floyd's bottom-up construction |
| `int[] toArray()` | Copy of the used slots |
| `HeapTree.Order getOrder()` | Min or max |
| `SinglyLinkedList<Integer> levelOrder()` | Also `preorder()`, `inorder()`, `postorder()` and their `print` versions |

## Time and Space Complexity

| Operation | BinaryTree | BinarySearchTree | AVLTree | HeapTree |
|---|---|---|---|---|
| insert | O(log n) | O(log n), worst O(n) | O(log n) | O(log n) amortised |
| search | not offered | O(log n), worst O(n) | O(log n) | not offered |
| delete / extractRoot | not offered | O(log n), worst O(n) | O(log n) | O(log n) |
| findMin, findMax / peek | not offered | O(log n), worst O(n) | O(log n) | O(1), root only |
| range with k results | not offered | O(h + k) | O(log n + k) | not offered |
| buildHeap | not offered | not offered | not offered | O(n) |
| height | O(n) | O(n) | O(1) | O(1) |
| Traversal | O(n) | O(n) | O(n) | O(n) |
| Space | O(n) | O(n) | O(n) | O(n) |

**No recursion where trees can be deep.** A plain search tree can degenerate into a chain. All `LinkedTree` traversals therefore use the library's own stack and queue; the test suite walks a tree with 200,000 levels.

## Usage Example

```java
import algodat.tree.AVLTree;
import algodat.tree.HeapTree;

AVLTree<Integer> tree = new AVLTree<>();
for (int key = 1; key <= 7; key++) {
    tree.insert(key);                    // sorted input, yet the tree stays balanced
}
System.out.print(tree.render());         // root 4, children 2 and 6
tree.delete(4);
tree.printInorder();                     // Inorder    : [1 -> 2 -> 3 -> 5 -> 6 -> 7]
System.out.println(tree.range(2, 5));    // [2 -> 3 -> 5]

HeapTree heap = new HeapTree(HeapTree.Order.MAX);
heap.buildHeap(new int[] {40, 10, 90, 30});
int largest = heap.extractRoot();        // 90
```

## Run the Demo

```
java -cp out algodat.demo.TreeDemo
```

Compile first; see [Quick Start](../README.md#quick-start).

---

[Prev: Queue](QUEUE.md) | [Home](../README.md) | [Next: Graph](GRAPH.md)
