package algodat.queue;

import algodat.linkedlist.SinglyLinkedList;
import java.util.NoSuchElementException;

/**
 * Unbounded FIFO queue over a {@link SinglyLinkedList}: enqueue at the tail, dequeue at the head.
 *
 * @param <T> element type
 */
public final class LinkedQueue<T> implements Queue<T> {
    private final SinglyLinkedList<T> items = new SinglyLinkedList<>();

    /** Creates an empty queue. */
    public LinkedQueue() {
    }

    @Override
    public void enqueue(T value) {
        items.append(value);
    }

    @Override
    public T dequeue() {
        T value = peek();
        items.removeFirst();
        return value;
    }

    @Override
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("the queue is empty");
        }
        return items.get(0);
    }

    @Override
    public int size() {
        return items.getLength();
    }

    @Override
    public void clear() {
        items.clear();
    }

    @Override
    public String toString() {
        return "front " + items + " rear";
    }
}
