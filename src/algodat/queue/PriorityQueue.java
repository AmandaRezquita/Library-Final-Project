package algodat.queue;

import java.util.NoSuchElementException;

/**
 * Priority queue on a binary min-heap of {@link PriorityNode}s: enqueue and dequeue are O(log n)
 * instead of the O(n) insertion of a sorted chain. Lower numbers are served first and equal
 * priorities keep their arrival order.
 *
 * <p>Prim and Dijkstra in {@code algodat.graph} run on this class.
 *
 * @param <T> element type
 */
public final class PriorityQueue<T> implements Queue<T> {
    private PriorityNode<T>[] heap = newArray(16);
    private int size;
    private long arrivals;

    /** Creates an empty queue. */
    public PriorityQueue() {
    }

    /** {@inheritDoc} The value gets priority 0. */
    @Override
    public void enqueue(T value) {
        enqueue(value, 0);
    }

    /**
     * Adds a value with a priority.
     *
     * @param value value to add
     * @param priority lower is served first; {@code NaN} is rejected
     */
    public void enqueue(T value, double priority) {
        if (Double.isNaN(priority)) {
            throw new IllegalArgumentException("priority must be a number");
        }
        if (size == heap.length) {
            PriorityNode<T>[] larger = newArray(size * 2);
            System.arraycopy(heap, 0, larger, 0, size);
            heap = larger;
        }
        PriorityNode<T> node = new PriorityNode<>(value, priority, arrivals++);
        int hole = size++;
        while (hole > 0 && node.compareTo(heap[(hole - 1) / 2]) < 0) {
            heap[hole] = heap[(hole - 1) / 2];
            hole = (hole - 1) / 2;
        }
        heap[hole] = node;
    }

    @Override
    public T dequeue() {
        return dequeueNode().getData();
    }

    /** {@return the removed entry together with its priority} */
    public PriorityNode<T> dequeueNode() {
        PriorityNode<T> root = first();
        PriorityNode<T> last = heap[--size];
        heap[size] = null;
        if (size > 0) {
            int hole = 0;
            while (2 * hole + 1 < size) {
                int child = 2 * hole + 1;
                if (child + 1 < size && heap[child + 1].compareTo(heap[child]) < 0) {
                    child++;
                }
                if (last.compareTo(heap[child]) <= 0) {
                    break;
                }
                heap[hole] = heap[child];
                hole = child;
            }
            heap[hole] = last;
        }
        return root;
    }

    @Override
    public T peek() {
        return first().getData();
    }

    /** {@return the priority of the next value} */
    public double peekPriority() {
        return first().getPriority();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        heap = newArray(16);
        size = 0;
    }

    /** {@return entries as {@code value@priority} in internal heap order; only the first is sorted} */
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("next [");
        for (int i = 0; i < size; i++) {
            text.append(i == 0 ? "" : ", ").append(heap[i]);
        }
        return text.append("]").toString();
    }

    private PriorityNode<T> first() {
        if (isEmpty()) {
            throw new NoSuchElementException("the queue is empty");
        }
        return heap[0];
    }

    @SuppressWarnings({"unchecked", "rawtypes"}) // Java cannot create generic arrays directly
    private static <T> PriorityNode<T>[] newArray(int capacity) {
        return (PriorityNode<T>[]) new PriorityNode[capacity];
    }
}
