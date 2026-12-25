package algodat.linkedlist;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Abstract linked list. All CRUD logic lives here once; a concrete list only answers three
 * questions (the Template Method pattern):
 *
 * <ol>
 *   <li>{@link #newNode} - which node type do I use?
 *   <li>{@link #link} - what does it mean to connect two nodes?
 *   <li>{@link #seal} - what should the two ends of the chain point to?
 * </ol>
 *
 * <p>Invalid indexes raise {@link IndexOutOfBoundsException} and reading from an empty list raises
 * {@link NoSuchElementException}, so a stored {@code null} is never confused with "nothing there".
 *
 * @param <T> element type
 */
public abstract class LinkedList<T> implements Iterable<T> {
    /** First node, or {@code null} when empty. */
    protected Node<T> head;
    /** Last node, or {@code null} when empty. */
    protected Node<T> tail;
    /** Number of nodes. */
    protected int length;

    /** Creates an empty list. */
    protected LinkedList() {
    }

    // ---- hooks -------------------------------------------------------------------------------

    /**
     * Creates the node type used by this list.
     *
     * @param value value to wrap
     * @return a new, unlinked node
     */
    protected abstract Node<T> newNode(T value);

    /**
     * Connects {@code left} to {@code right}.
     *
     * @param left non-null node
     * @param right following node, or {@code null}
     */
    protected abstract void link(Node<T> left, Node<T> right);

    /** Restores what the ends must point to. Called only when the list is not empty. */
    protected abstract void seal();

    /**
     * Checks every structural rule of this list by walking it.
     *
     * @return {@code true} when links, ends and length agree
     */
    public abstract boolean verifyInvariant();

    // ---- node-level access for cooperating packages -----------------------------------------

    /** {@return the first node, or {@code null}} */
    public Node<T> getHead() {
        return head;
    }

    /**
     * Replaces the head.
     *
     * @param head new first node; call {@link #restoreLinks()} once relinking is finished
     */
    public void setHead(Node<T> head) {
        this.head = head;
    }

    /** {@return the last node, or {@code null}} */
    public Node<T> getTail() {
        return tail;
    }

    /**
     * Replaces the tail.
     *
     * @param tail new last node; call {@link #restoreLinks()} once relinking is finished
     */
    public void setTail(Node<T> tail) {
        this.tail = tail;
    }

    /**
     * Repairs length, tail, back-links and ring closure after external code has rearranged
     * {@code next} references. The chain must start at {@code head} and end with {@code null}.
     */
    public void restoreLinks() {
        length = 0;
        tail = null;
        for (Node<T> node = head; node != null; node = node.getNext()) {
            if (tail != null) {
                link(tail, node);
            }
            tail = node;
            length++;
        }
        if (head != null) {
            seal();
        }
    }

    // ---- size --------------------------------------------------------------------------------

    /** {@return the number of elements, in O(1)} */
    public int getLength() {
        return length;
    }

    /** {@return whether the list has no elements} */
    public boolean isEmpty() {
        return length == 0;
    }

    /** Removes every element in O(1). */
    public void clear() {
        head = null;
        tail = null;
        length = 0;
    }

    // ---- create ------------------------------------------------------------------------------

    /**
     * Adds an element at the end.
     *
     * @param value value to add after the last element, in O(1)
     */
    public void append(T value) {
        Node<T> node = newNode(value);
        if (isEmpty()) {
            head = node;
        } else {
            link(tail, node);
        }
        tail = node;
        length++;
        seal();
    }

    /**
     * Adds an element at the front.
     *
     * @param value value to add before the first element, in O(1)
     */
    public void prepend(T value) {
        Node<T> node = newNode(value);
        if (isEmpty()) {
            tail = node;
        } else {
            link(node, head);
        }
        head = node;
        length++;
        seal();
    }

    /**
     * Inserts a value so that it ends up at {@code index}.
     *
     * @param index position from 0 to {@link #getLength()} inclusive
     * @param value value to insert
     */
    public void insert(int index, T value) {
        if (index == length) {
            append(value);
        } else if (index == 0) {
            prepend(value);
        } else {
            Node<T> before = nodeAt(index - 1);
            Node<T> after = before.getNext();
            Node<T> node = newNode(value);
            link(before, node);
            link(node, after);
            length++;
        }
    }

    // ---- read / update -----------------------------------------------------------------------

    /**
     * Reads the element at a position.
     *
     * @param index position from 0 to {@code length - 1}
     * @return the element
     */
    public T get(int index) {
        return nodeAt(index).getData();
    }

    /**
     * Replaces the element at a position.
     *
     * @param index position from 0 to {@code length - 1}
     * @param value replacement
     * @return the previous element
     */
    public T set(int index, T value) {
        Node<T> node = nodeAt(index);
        T old = node.getData();
        node.setData(value);
        return old;
    }

    /**
     * Finds the first occurrence of a value.
     *
     * @param value value to look for; may be {@code null}
     * @return its index, or -1
     */
    public int indexOf(T value) {
        int index = 0;
        for (T item : this) {
            if (Objects.equals(item, value)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    /**
     * Tests membership.
     *
     * @param value value to look for
     * @return whether the value is present
     */
    public boolean contains(T value) {
        return indexOf(value) >= 0;
    }

    // ---- delete ------------------------------------------------------------------------------

    /** {@return the removed first element, in O(1)} */
    public T removeFirst() {
        requireNotEmpty();
        Node<T> removed = head;
        if (length == 1) {
            clear();
        } else {
            head = removed.getNext();
            length--;
            seal();
        }
        return removed.getData();
    }

    /** {@return the removed last element; O(1) in doubly linked lists, O(n) in singly linked ones} */
    public T removeLast() {
        requireNotEmpty();
        Node<T> removed = tail;
        if (length == 1) {
            clear();
        } else {
            tail = nodeAt(length - 2);
            length--;
            seal();
        }
        return removed.getData();
    }

    /**
     * Removes the element at a position.
     *
     * @param index position from 0 to {@code length - 1}
     * @return the removed element
     */
    public T remove(int index) {
        requireIndex(index);
        if (index == 0) {
            return removeFirst();
        }
        if (index == length - 1) {
            return removeLast();
        }
        Node<T> before = nodeAt(index - 1);
        Node<T> removed = before.getNext();
        link(before, removed.getNext());
        length--;
        return removed.getData();
    }

    /**
     * Removes the first occurrence of a value.
     *
     * @param value value to remove
     * @return whether something was removed
     */
    public boolean removeValue(T value) {
        int index = indexOf(value);
        if (index < 0) {
            return false;
        }
        remove(index);
        return true;
    }

    // ---- whole-list operations ---------------------------------------------------------------

    /** Reverses the list in place in O(n) time and O(1) space. */
    public void reverse() {
        if (length < 2) {
            return;
        }
        Node<T> previous = null;
        Node<T> current = head;
        for (int i = 0; i < length; i++) {
            Node<T> next = current.getNext();
            link(current, previous);
            previous = current;
            current = next;
        }
        tail = head;
        head = previous;
        seal();
    }

    /** Prints {@link #toString()} on its own line. */
    public void printList() {
        System.out.println(this);
    }

    /** {@inheritDoc} The iterator visits exactly {@code length} nodes, so rings terminate too. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> node = head;
            private int remaining = length;

            @Override
            public boolean hasNext() {
                return remaining > 0;
            }

            @Override
            public T next() {
                if (remaining == 0) {
                    throw new NoSuchElementException("no more elements");
                }
                T value = node.getData();
                node = node.getNext();
                remaining--;
                return value;
            }
        };
    }

    // ---- helpers -----------------------------------------------------------------------------

    /**
     * Locates a node by walking from the head. Doubly linked lists override this to start from the
     * closer end.
     *
     * @param index position from 0 to {@code length - 1}
     * @return the node
     */
    protected Node<T> nodeAt(int index) {
        requireIndex(index);
        if (index == length - 1) {
            return tail;
        }
        Node<T> node = head;
        for (int i = 0; i < index; i++) {
            node = node.getNext();
        }
        return node;
    }

    /**
     * Rejects positions that do not exist.
     *
     * @param index position that must refer to an existing element
     */
    protected final void requireIndex(int index) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException("index " + index + ", length " + length);
        }
    }

    private void requireNotEmpty() {
        if (isEmpty()) {
            throw new NoSuchElementException("the list is empty");
        }
    }

    /**
     * Joins all elements into one string.
     *
     * @param arrow separator placed between elements
     * @return the joined text, or an empty string
     */
    protected final String join(String arrow) {
        StringBuilder text = new StringBuilder();
        boolean first = true;
        for (T item : this) {
            text.append(first ? "" : arrow).append(item);
            first = false;
        }
        return text.toString();
    }
}
