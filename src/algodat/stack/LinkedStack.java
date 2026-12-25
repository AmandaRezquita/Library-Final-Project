package algodat.stack;

import algodat.linkedlist.SinglyLinkedList;
import java.util.NoSuchElementException;

/**
 * Unbounded stack that composes a {@link SinglyLinkedList}. The top is the head of the list, so
 * every operation is O(1).
 *
 * @param <T> element type
 */
public final class LinkedStack<T> implements Stack<T> {
    private final SinglyLinkedList<T> items = new SinglyLinkedList<>();

    /** Creates an empty stack. */
    public LinkedStack() {
    }

    @Override
    public void push(T value) {
        items.prepend(value);
    }

    @Override
    public T pop() {
        T value = peek();
        items.removeFirst();
        return value;
    }

    @Override
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("the stack is empty");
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
    public void printStack() {
        System.out.println(this);
    }

    /** {@return the content from top to bottom} */
    @Override
    public String toString() {
        return "top " + items;
    }
}
