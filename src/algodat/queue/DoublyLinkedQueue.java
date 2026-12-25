package algodat.queue;

import algodat.linkedlist.DoublyLinkedList;
import java.util.NoSuchElementException;

/**
 * Double-ended queue over a {@link DoublyLinkedList}. Used as a plain {@link Queue} it is FIFO; the
 * extra methods open the other end in O(1) as well.
 *
 * @param <T> element type
 */
public final class DoublyLinkedQueue<T> implements Queue<T> {
    private final DoublyLinkedList<T> items = new DoublyLinkedList<>();

    /** Creates an empty queue. */
    public DoublyLinkedQueue() {
    }

    @Override
    public void enqueue(T value) {
        items.append(value);
    }

    /**
     * Adds a value at the front.
     *
     * @param value value to add in front of everything else
     */
    public void enqueueFront(T value) {
        items.prepend(value);
    }

    @Override
    public T dequeue() {
        T value = peek();
        items.removeFirst();
        return value;
    }

    /** {@return the removed rear value} */
    public T dequeueRear() {
        T value = peekRear();
        items.removeLast();
        return value;
    }

    @Override
    public T peek() {
        requireNotEmpty();
        return items.getHead().getData();
    }

    /** {@return the rear value, which stays in the queue} */
    public T peekRear() {
        requireNotEmpty();
        return items.getTail().getData();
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

    private void requireNotEmpty() {
        if (isEmpty()) {
            throw new NoSuchElementException("the queue is empty");
        }
    }
}
