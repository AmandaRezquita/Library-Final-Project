package algodat.tree;

/**
 * Complete binary tree filled in level order.
 *
 * <p>Instead of searching for the first gap with an O(n) breadth-first walk, {@link #insert} computes
 * the path. If nodes are numbered 1, 2, 3, ... in level order, the binary digits of the new number
 * after the leading 1 spell the route from the root: 0 is left, 1 is right. Insertion is O(log n).
 *
 * @param <T> element type
 */
public final class BinaryTree<T> extends LinkedTree<T> {

    /** Creates an empty tree. */
    public BinaryTree() {
    }

    /** {@inheritDoc} Always succeeds. */
    @Override
    public boolean insert(T value) {
        TreeNode<T> added = new TreeNode<>(value);
        int number = ++size;
        if (number == 1) {
            root = added;
            return true;
        }
        TreeNode<T> parent = root;
        for (int bit = Integer.highestOneBit(number) >> 1; bit > 1; bit >>= 1) {
            parent = (number & bit) == 0 ? parent.getLeft() : parent.getRight();
        }
        if ((number & 1) == 0) {
            parent.setLeft(added);
        } else {
            parent.setRight(added);
        }
        return true;
    }
}
