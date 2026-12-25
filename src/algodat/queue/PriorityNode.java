package algodat.queue;

/**
 * Entry of a {@link PriorityQueue}: a value, its priority and its arrival number. The arrival number
 * breaks ties, so equal priorities leave in FIFO order.
 *
 * @param <T> element type
 */
public final class PriorityNode<T> implements Comparable<PriorityNode<T>> {
    private final T data;
    private final double priority;
    private final long arrival;

    PriorityNode(T data, double priority, long arrival) {
        this.data = data;
        this.priority = priority;
        this.arrival = arrival;
    }

    /** {@return the stored value} */
    public T getData() {
        return data;
    }

    /** {@return the priority; lower is served first} */
    public double getPriority() {
        return priority;
    }

    @Override
    public int compareTo(PriorityNode<T> other) {
        int byPriority = Double.compare(priority, other.priority);
        return byPriority != 0 ? byPriority : Long.compare(arrival, other.arrival);
    }

    @Override
    public String toString() {
        return data + "@" + (priority == Math.rint(priority) ? String.valueOf((long) priority)
                : String.valueOf(priority));
    }
}
