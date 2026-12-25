package algodat.queue;

import java.util.NoSuchElementException;

/**
 * Fixed-capacity FIFO ring buffer. No node is allocated per element, and freed slots are reused by
 * wrapping indexes around the end of the array.
 *
 * @param <T> element type
 */
public final class CircularArrayQueue<T> implements Queue<T> {
    private final Object[] slots;
    private int front;
    private int size;

    /**
     * Creates an empty queue.
     *
     * @param capacity maximum number of elements, greater than zero
     */
    public CircularArrayQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive, got " + capacity);
        }
        slots = new Object[capacity];
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalStateException if the queue is full
     */
    @Override
    public void enqueue(T value) {
        if (!offer(value)) {
            throw new IllegalStateException("the queue is full (capacity " + slots.length + ")");
        }
    }

    /**
     * Adds a value only if there is room.
     *
     * @param value value to add
     * @return whether the value was added
     */
    public boolean offer(T value) {
        if (isFull()) {
            return false;
        }
        slots[slot(size)] = value;
        size++;
        return true;
    }

    @Override
    public T dequeue() {
        T value = peek();
        slots[front] = null; // let the garbage collector reclaim the element
        front = slot(1);
        size--;
        return value;
    }

    @Override
    @SuppressWarnings("unchecked") // only offer(T) writes into the array
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("the queue is empty");
        }
        return (T) slots[front];
    }

    @Override
    public int size() {
        return size;
    }

    /** {@return whether every slot is occupied} */
    public boolean isFull() {
        return size == slots.length;
    }

    /** {@return the maximum number of elements} */
    public int getCapacity() {
        return slots.length;
    }

    @Override
    public void clear() {
        while (!isEmpty()) {
            dequeue();
        }
        front = 0;
    }

    /** {@return the physical array, with {@code _} for free slots and {@code *} at the front slot} */
    public String toSlotString() {
        StringBuilder text = new StringBuilder("|");
        for (int i = 0; i < slots.length; i++) {
            int offset = Math.floorMod(i - front, slots.length);
            text.append(i == front ? "*" : " ").append(offset < size ? slots[i] : "_").append(" |");
        }
        return text.toString();
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("front [");
        for (int i = 0; i < size; i++) {
            text.append(i == 0 ? "" : ", ").append(slots[slot(i)]);
        }
        return text.append("] rear").toString();
    }

    /** Maps a logical offset from the front to a physical array index. */
    private int slot(int offset) {
        return (int) (((long) front + offset) % slots.length);
    }
}
