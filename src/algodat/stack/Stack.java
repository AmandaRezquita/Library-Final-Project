package algodat.stack;

/**
 * Last-in, first-out collection.
 *
 * @param <T> element type
 */
public interface Stack<T> {

    /**
     * Adds a value on top.
     *
     * @param value value to place on top
     */
    void push(T value);

    /**
     * Removes the top value.
     *
     * @return the removed value
     * @throws java.util.NoSuchElementException if the stack is empty
     */
    T pop();

    /**
     * Reads the top value without removing it.
     *
     * @return the top value
     * @throws java.util.NoSuchElementException if the stack is empty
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

    /** Prints the content from top to bottom. */
    void printStack();
}
