package algodat.queue;

/**
 * Collection whose removal order is decided by the implementation: arrival order for FIFO queues,
 * priority order for {@link PriorityQueue}.
 *
 * @param <T> element type
 */
public interface Queue<T> {

    /**
     * Adds a value.
     *
     * @param value value to add
     */
    void enqueue(T value);

    /**
     * Removes the next value.
     *
     * @return the removed value
     * @throws java.util.NoSuchElementException if the queue is empty
     */
    T dequeue();

    /**
     * Reads the next value without removing it.
     *
     * @return the next value
     * @throws java.util.NoSuchElementException if the queue is empty
     */
    T peek();

    /** {@return the number of stored values} */
    int size();

    /** {@return whether nothing is stored} */
    default boolean isEmpty() {
        return size() == 0;
    }

    /** Removes everything. */
    void clear();

    /** Prints the content on one line. */
    default void printQueue() {
        System.out.println(this);
    }
}
