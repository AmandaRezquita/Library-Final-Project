package algodat.tree;

import algodat.linkedlist.SinglyLinkedList;
import algodat.stack.LinkedStack;
import java.util.NoSuchElementException;

/**
 * Binary search tree with unique keys: everything left of a node is smaller, everything right of it
 * is larger.
 *
 * @param <T> comparable element type
 */
public class BinarySearchTree<T extends Comparable<? super T>> extends LinkedTree<T> {

    /** Creates an empty tree. */
    public BinarySearchTree() {
    }

    /** {@inheritDoc} Duplicates are rejected and return {@code false}. */
    @Override
    public boolean insert(T value) {
        TreeNode<T> parent = null;
        TreeNode<T> node = root;
        int side = value.compareTo(value); // fails fast on null, even for an empty tree
        while (node != null) {
            side = value.compareTo(node.getData());
            if (side == 0) {
                return false;
            }
            parent = node;
            node = side < 0 ? node.getLeft() : node.getRight();
        }
        TreeNode<T> added = new TreeNode<>(value);
        if (parent == null) {
            root = added;
        } else if (side < 0) {
            parent.setLeft(added);
        } else {
            parent.setRight(added);
        }
        size++;
        return true;
    }

    /**
     * Tests membership.
     *
     * @param value value to look for
     * @return whether the value is present
     */
    public boolean search(T value) {
        TreeNode<T> node = root;
        while (node != null) {
            int side = value.compareTo(node.getData());
            if (side == 0) {
                return true;
            }
            node = side < 0 ? node.getLeft() : node.getRight();
        }
        return false;
    }

    /** {@return the smallest value} */
    public T findMin() {
        TreeNode<T> node = requireRoot();
        while (node.getLeft() != null) {
            node = node.getLeft();
        }
        return node.getData();
    }

    /** {@return the largest value} */
    public T findMax() {
        TreeNode<T> node = requireRoot();
        while (node.getRight() != null) {
            node = node.getRight();
        }
        return node.getData();
    }

    /**
     * Removes a value. A leaf disappears, a node with one child is replaced by that child, and a node
     * with two children takes the value of its inorder successor, which is then unlinked instead.
     *
     * @param value value to remove
     * @return whether the value was present
     */
    public boolean delete(T value) {
        TreeNode<T> parent = null;
        TreeNode<T> node = root;
        while (node != null) {
            int side = value.compareTo(node.getData());
            if (side == 0) {
                break;
            }
            parent = node;
            node = side < 0 ? node.getLeft() : node.getRight();
        }
        if (node == null) {
            return false;
        }
        if (node.getLeft() != null && node.getRight() != null) {
            TreeNode<T> successor = node.getRight();
            parent = node;
            while (successor.getLeft() != null) {
                parent = successor;
                successor = successor.getLeft();
            }
            node.setData(successor.getData());
            node = successor;
        }
        TreeNode<T> child = node.getLeft() != null ? node.getLeft() : node.getRight();
        if (parent == null) {
            root = child;
        } else if (parent.getLeft() == node) {
            parent.setLeft(child);
        } else {
            parent.setRight(child);
        }
        size--;
        return true;
    }

    /**
     * Lists all values between two bounds, skipping subtrees that cannot contain any.
     *
     * @param low smallest accepted value
     * @param high largest accepted value
     * @return matching values in ascending order
     */
    public SinglyLinkedList<T> range(T low, T high) {
        SinglyLinkedList<T> found = new SinglyLinkedList<>();
        LinkedStack<TreeNode<T>> stack = new LinkedStack<>();
        TreeNode<T> node = root;
        while (node != null || !stack.isEmpty()) {
            while (node != null) {
                if (node.getData().compareTo(low) >= 0) {
                    stack.push(node);
                    node = node.getLeft();
                } else {
                    node = node.getRight();
                }
            }
            if (stack.isEmpty()) {
                break;
            }
            node = stack.pop();
            if (node.getData().compareTo(high) > 0) {
                break;
            }
            found.append(node.getData());
            node = node.getRight();
        }
        return found;
    }

    /** {@return whether an inorder walk is strictly ascending and visits exactly {@code size} nodes} */
    public boolean verifyInvariant() {
        SinglyLinkedList<T> values = inorder();
        T previous = null;
        for (T value : values) {
            if (previous != null && previous.compareTo(value) >= 0) {
                return false;
            }
            previous = value;
        }
        return values.getLength() == size;
    }

    private TreeNode<T> requireRoot() {
        if (root == null) {
            throw new NoSuchElementException("the tree is empty");
        }
        return root;
    }
}
