package algodat.tree;

/**
 * Self-balancing binary search tree. After every change the two subtrees of each node differ by at
 * most one level, which keeps search, insert and delete at O(log n) for every input order.
 *
 * @param <T> comparable element type
 */
public final class AVLTree<T extends Comparable<? super T>> extends BinarySearchTree<T> {

    /** Creates an empty tree. */
    public AVLTree() {
    }

    @Override
    public boolean insert(T value) {
        if (search(value)) {
            return false;
        }
        root = insertBelow(root, value);
        size++;
        return true;
    }

    @Override
    public boolean delete(T value) {
        if (!search(value)) {
            return false;
        }
        root = deleteBelow(root, value);
        size--;
        return true;
    }

    /** {@inheritDoc} The height is stored in the root, so this is O(1). */
    @Override
    public int height() {
        return heightOf(root);
    }

    /** {@inheritDoc} Also checks stored heights and the balance of every node. */
    @Override
    public boolean verifyInvariant() {
        return super.verifyInvariant() && isBalanced(root);
    }

    private TreeNode<T> insertBelow(TreeNode<T> node, T value) {
        if (node == null) {
            return new TreeNode<>(value);
        }
        if (value.compareTo(node.getData()) < 0) {
            node.setLeft(insertBelow(node.getLeft(), value));
        } else {
            node.setRight(insertBelow(node.getRight(), value));
        }
        return rebalance(node);
    }

    private TreeNode<T> deleteBelow(TreeNode<T> node, T value) {
        int side = value.compareTo(node.getData());
        if (side < 0) {
            node.setLeft(deleteBelow(node.getLeft(), value));
        } else if (side > 0) {
            node.setRight(deleteBelow(node.getRight(), value));
        } else if (node.getLeft() == null) {
            return node.getRight();
        } else if (node.getRight() == null) {
            return node.getLeft();
        } else {
            TreeNode<T> successor = node.getRight();
            while (successor.getLeft() != null) {
                successor = successor.getLeft();
            }
            node.setData(successor.getData());
            node.setRight(deleteBelow(node.getRight(), successor.getData()));
        }
        return rebalance(node);
    }

    /** Applies one of the four rotation cases (LL, LR, RR, RL) if a node leans too far. */
    private TreeNode<T> rebalance(TreeNode<T> node) {
        updateHeight(node);
        int balance = balanceOf(node);
        if (balance > 1) {
            if (balanceOf(node.getLeft()) < 0) {
                node.setLeft(rotateLeft(node.getLeft()));
            }
            return rotateRight(node);
        }
        if (balance < -1) {
            if (balanceOf(node.getRight()) > 0) {
                node.setRight(rotateRight(node.getRight()));
            }
            return rotateLeft(node);
        }
        return node;
    }

    private TreeNode<T> rotateRight(TreeNode<T> node) {
        TreeNode<T> pivot = node.getLeft();
        node.setLeft(pivot.getRight());
        pivot.setRight(node);
        updateHeight(node);
        updateHeight(pivot);
        return pivot;
    }

    private TreeNode<T> rotateLeft(TreeNode<T> node) {
        TreeNode<T> pivot = node.getRight();
        node.setRight(pivot.getLeft());
        pivot.setLeft(node);
        updateHeight(node);
        updateHeight(pivot);
        return pivot;
    }

    private void updateHeight(TreeNode<T> node) {
        node.height = 1 + Math.max(heightOf(node.getLeft()), heightOf(node.getRight()));
    }

    private int heightOf(TreeNode<T> node) {
        return node == null ? 0 : node.height;
    }

    private int balanceOf(TreeNode<T> node) {
        return heightOf(node.getLeft()) - heightOf(node.getRight());
    }

    private boolean isBalanced(TreeNode<T> node) {
        return node == null || (Math.abs(balanceOf(node)) <= 1
                && node.height == 1 + Math.max(heightOf(node.getLeft()), heightOf(node.getRight()))
                && isBalanced(node.getLeft())
                && isBalanced(node.getRight()));
    }
}
