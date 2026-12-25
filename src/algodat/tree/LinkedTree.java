package algodat.tree;

import algodat.linkedlist.SinglyLinkedList;
import algodat.queue.LinkedQueue;
import algodat.stack.LinkedStack;

/**
 * What all node-based trees share: size, height, rendering and the four traversals.
 *
 * <p>Traversals are iterative and use Algodat's own stack and queue, so even a degenerate tree with
 * a million levels cannot overflow the call stack.
 *
 * @param <T> element type
 */
public abstract class LinkedTree<T> {
    /** Topmost node, or {@code null} when empty. */
    protected TreeNode<T> root;
    /** Number of nodes. */
    protected int size;

    /** Creates an empty tree. */
    protected LinkedTree() {
    }

    /**
     * Adds a value at the position required by the concrete tree.
     *
     * @param value value to add
     * @return whether the tree changed
     */
    public abstract boolean insert(T value);

    /** {@return the root node, or {@code null}} */
    public TreeNode<T> getRoot() {
        return root;
    }

    /** {@return the number of values} */
    public int size() {
        return size;
    }

    /** {@return whether the tree has no values} */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Removes every value. */
    public void clear() {
        root = null;
        size = 0;
    }

    /** {@return the number of levels: 0 for an empty tree, 1 for a single node} */
    public int height() {
        int levels = 0;
        LinkedQueue<TreeNode<T>> queue = new LinkedQueue<>();
        enqueueIfPresent(queue, root);
        while (!queue.isEmpty()) {
            levels++;
            for (int left = queue.size(); left > 0; left--) {
                TreeNode<T> node = queue.dequeue();
                enqueueIfPresent(queue, node.getLeft());
                enqueueIfPresent(queue, node.getRight());
            }
        }
        return levels;
    }

    /** {@return values in root, left, right order} */
    public SinglyLinkedList<T> preorder() {
        SinglyLinkedList<T> visited = new SinglyLinkedList<>();
        LinkedStack<TreeNode<T>> stack = new LinkedStack<>();
        pushIfPresent(stack, root);
        while (!stack.isEmpty()) {
            TreeNode<T> node = stack.pop();
            visited.append(node.getData());
            pushIfPresent(stack, node.getRight());
            pushIfPresent(stack, node.getLeft());
        }
        return visited;
    }

    /** {@return values in left, root, right order} */
    public SinglyLinkedList<T> inorder() {
        SinglyLinkedList<T> visited = new SinglyLinkedList<>();
        LinkedStack<TreeNode<T>> stack = new LinkedStack<>();
        TreeNode<T> node = root;
        while (node != null || !stack.isEmpty()) {
            while (node != null) {
                stack.push(node);
                node = node.getLeft();
            }
            node = stack.pop();
            visited.append(node.getData());
            node = node.getRight();
        }
        return visited;
    }

    /** {@return values in left, right, root order} */
    public SinglyLinkedList<T> postorder() {
        // Postorder is the mirror of a root-right-left walk, and prepending mirrors in O(1) per value.
        SinglyLinkedList<T> visited = new SinglyLinkedList<>();
        LinkedStack<TreeNode<T>> stack = new LinkedStack<>();
        pushIfPresent(stack, root);
        while (!stack.isEmpty()) {
            TreeNode<T> node = stack.pop();
            visited.prepend(node.getData());
            pushIfPresent(stack, node.getLeft());
            pushIfPresent(stack, node.getRight());
        }
        return visited;
    }

    /** {@return values level by level, left to right} */
    public SinglyLinkedList<T> levelOrder() {
        SinglyLinkedList<T> visited = new SinglyLinkedList<>();
        LinkedQueue<TreeNode<T>> queue = new LinkedQueue<>();
        enqueueIfPresent(queue, root);
        while (!queue.isEmpty()) {
            TreeNode<T> node = queue.dequeue();
            visited.append(node.getData());
            enqueueIfPresent(queue, node.getLeft());
            enqueueIfPresent(queue, node.getRight());
        }
        return visited;
    }

    /** Prints the preorder traversal. */
    public void printPreorder() {
        System.out.println("Preorder   : " + preorder());
    }

    /** Prints the inorder traversal. */
    public void printInorder() {
        System.out.println("Inorder    : " + inorder());
    }

    /** Prints the postorder traversal. */
    public void printPostorder() {
        System.out.println("Postorder  : " + postorder());
    }

    /** Prints the level-order traversal. */
    public void printLevelOrder() {
        System.out.println("Level order: " + levelOrder());
    }

    /**
     * Draws the tree as indented ASCII art. Intended for trees small enough to read.
     *
     * @return one line per node; {@code L} and {@code R} mark left and right children
     */
    public String render() {
        if (root == null) {
            return "(empty)\n";
        }
        StringBuilder text = new StringBuilder().append(root).append('\n');
        renderChildren(root, "", text);
        return text.toString();
    }

    private void renderChildren(TreeNode<T> node, String indent, StringBuilder text) {
        TreeNode<T> left = node.getLeft();
        TreeNode<T> right = node.getRight();
        if (left != null) {
            boolean last = right == null;
            text.append(indent).append(last ? "`-- L " : "|-- L ").append(left).append('\n');
            renderChildren(left, indent + (last ? "    " : "|   "), text);
        }
        if (right != null) {
            text.append(indent).append("`-- R ").append(right).append('\n');
            renderChildren(right, indent + "    ", text);
        }
    }

    private static <T> void pushIfPresent(LinkedStack<TreeNode<T>> stack, TreeNode<T> node) {
        if (node != null) {
            stack.push(node);
        }
    }

    private static <T> void enqueueIfPresent(LinkedQueue<TreeNode<T>> queue, TreeNode<T> node) {
        if (node != null) {
            queue.enqueue(node);
        }
    }
}
