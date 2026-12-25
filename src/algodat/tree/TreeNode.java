package algodat.tree;

/**
 * Node of a binary tree.
 *
 * @param <T> element type
 */
public final class TreeNode<T> {
    private T data;
    private TreeNode<T> left;
    private TreeNode<T> right;
    /** Levels in this subtree; maintained by {@link AVLTree} only. */
    int height = 1;

    /**
     * Creates a leaf.
     *
     * @param data value to store
     */
    public TreeNode(T data) {
        this.data = data;
    }

    /** {@return the stored value} */
    public T getData() {
        return data;
    }

    /**
     * Replaces the data.
     *
     * @param data the new value
     */
    public void setData(T data) {
        this.data = data;
    }

    /** {@return the left child, or {@code null}} */
    public TreeNode<T> getLeft() {
        return left;
    }

    /**
     * Replaces the left.
     *
     * @param left the new left child, or {@code null}
     */
    public void setLeft(TreeNode<T> left) {
        this.left = left;
    }

    /** {@return the right child, or {@code null}} */
    public TreeNode<T> getRight() {
        return right;
    }

    /**
     * Replaces the right.
     *
     * @param right the new right child, or {@code null}
     */
    public void setRight(TreeNode<T> right) {
        this.right = right;
    }

    /** {@return whether the node has no children} */
    public boolean isLeaf() {
        return left == null && right == null;
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
