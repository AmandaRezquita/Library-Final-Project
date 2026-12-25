package algodat.tree;

import algodat.linkedlist.SinglyLinkedList;
import java.util.NoSuchElementException;

/**
 * Binary heap stored in a growing {@code int[]}. The children of slot {@code i} are the slots
 * {@code 2i + 1} and {@code 2i + 2}, so no links are needed.
 */
public final class HeapTree {

    /** Which value sits at the root. */
    public enum Order {
        /** Smallest value first. */
        MIN,
        /** Largest value first. */
        MAX
    }

    private final Order order;
    private int[] slots = new int[8];
    private int size;

    /** Creates an empty min-heap. */
    public HeapTree() {
        this(Order.MIN);
    }

    /**
     * Creates an empty heap.
     *
     * @param order whether the smallest or the largest value is the root
     */
    public HeapTree(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order must not be null");
        }
        this.order = order;
    }

    /**
     * Adds a value.
     *
     * @param value value to add, in amortised O(log n)
     */
    public void insert(int value) {
        if (size == slots.length) {
            slots = copy(slots, size, size * 2);
        }
        int hole = size++;
        while (hole > 0 && comesFirst(value, slots[(hole - 1) / 2])) {
            slots[hole] = slots[(hole - 1) / 2];
            hole = (hole - 1) / 2;
        }
        slots[hole] = value;
    }

    /** {@return the root value, which stays in the heap} */
    public int peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("the heap is empty");
        }
        return slots[0];
    }

    /** {@return the removed root value, in O(log n)} */
    public int extractRoot() {
        int extracted = peek();
        size--;
        if (size > 0) {
            slots[0] = slots[size];
            siftDown(0);
        }
        return extracted;
    }

    /**
     * Replaces the content with the given values using Floyd's bottom-up method in O(n).
     *
     * @param values new content; the array itself is not modified
     */
    public void buildHeap(int[] values) {
        size = values.length;
        slots = copy(values, size, Math.max(8, size));
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    /** {@return the number of values} */
    public int size() {
        return size;
    }

    /** {@return whether the heap has no values} */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Removes every value. */
    public void clear() {
        size = 0;
    }

    /** {@return whether this is a min-heap or a max-heap} */
    public Order getOrder() {
        return order;
    }

    /** {@return a copy of the occupied slots} */
    public int[] toArray() {
        return copy(slots, size, size);
    }

    /** {@return the number of levels, 0 when empty} */
    public int height() {
        return Integer.SIZE - Integer.numberOfLeadingZeros(size);
    }

    /** {@return whether no child comes before its parent} */
    public boolean verifyInvariant() {
        for (int i = 1; i < size; i++) {
            if (comesFirst(slots[i], slots[(i - 1) / 2])) {
                return false;
            }
        }
        return true;
    }

    // ---- traversals (the depth is at most 31, so recursion is safe) -----------------------------

    /** {@return values in root, left, right order} */
    public SinglyLinkedList<Integer> preorder() {
        SinglyLinkedList<Integer> visited = new SinglyLinkedList<>();
        walk(0, 0, visited);
        return visited;
    }

    /** {@return values in left, root, right order} */
    public SinglyLinkedList<Integer> inorder() {
        SinglyLinkedList<Integer> visited = new SinglyLinkedList<>();
        walk(0, 1, visited);
        return visited;
    }

    /** {@return values in left, right, root order} */
    public SinglyLinkedList<Integer> postorder() {
        SinglyLinkedList<Integer> visited = new SinglyLinkedList<>();
        walk(0, 2, visited);
        return visited;
    }

    /** {@return values level by level, which is simply array order} */
    public SinglyLinkedList<Integer> levelOrder() {
        SinglyLinkedList<Integer> visited = new SinglyLinkedList<>();
        for (int i = 0; i < size; i++) {
            visited.append(slots[i]);
        }
        return visited;
    }

    /** Prints the preorder traversal. */
    public void printPreorder() {
        System.out.println("Preorder   : " + preorder());
    }

    /** Prints the inorder traversal. */
    public void printInorder() {
        System.out.println("Inorder    : " + inorder());
    }

    /** Prints the postorder traversal. */
    public void printPostorder() {
        System.out.println("Postorder  : " + postorder());
    }

    /** Prints the level-order traversal. */
    public void printLevelOrder() {
        System.out.println("Level order: " + levelOrder());
    }

    @Override
    public String toString() {
        return order + "-heap " + levelOrder();
    }

    /** Visits a subtree; {@code rootTurn} says after how many children the root itself is visited. */
    private void walk(int i, int rootTurn, SinglyLinkedList<Integer> visited) {
        if (i >= size) {
            return;
        }
        for (int turn = 0; turn <= 2; turn++) {
            if (turn == rootTurn) {
                visited.append(slots[i]);
            }
            if (turn < 2) {
                walk(2 * i + 1 + turn, rootTurn, visited);
            }
        }
    }

    private void siftDown(int hole) {
        int value = slots[hole];
        while (2 * hole + 1 < size) {
            int child = 2 * hole + 1;
            if (child + 1 < size && comesFirst(slots[child + 1], slots[child])) {
                child++;
            }
            if (!comesFirst(slots[child], value)) {
                break;
            }
            slots[hole] = slots[child];
            hole = child;
        }
        slots[hole] = value;
    }

    private boolean comesFirst(int a, int b) {
        return order == Order.MIN ? a < b : a > b;
    }

    private static int[] copy(int[] source, int count, int capacity) {
        int[] target = new int[capacity];
        System.arraycopy(source, 0, target, 0, count);
        return target;
    }
}
