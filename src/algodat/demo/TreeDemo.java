package algodat.demo;

import algodat.tree.AVLTree;
import algodat.tree.BinarySearchTree;
import algodat.tree.BinaryTree;
import algodat.tree.HeapTree;
import algodat.tree.LinkedTree;
import java.util.Arrays;
import java.util.NoSuchElementException;

/** Demonstrates the binary tree, the search trees and the heap. */
public final class TreeDemo {

    private TreeDemo() {
    }

    /**
     * Runs only this demo.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        run();
        Check.finish();
    }


    static void run() {
        Check.title("TREES - complete, ordered, balanced, heap-ordered");
        Check.section("BinaryTree fills level by level");
        BinaryTree<String> letters = new BinaryTree<>();
        fill(letters, "A", "B", "C", "D", "E", "F");
        System.out.print(letters.render());
        Check.that("preorder", letters.preorder(), "[A -> B -> D -> E -> C -> F]");
        Check.that("inorder", letters.inorder(), "[D -> B -> E -> A -> F -> C]");
        Check.that("postorder", letters.postorder(), "[D -> E -> B -> F -> C -> A]");
        Check.that("level order", letters.levelOrder(), "[A -> B -> C -> D -> E -> F]");

        Check.section("BinarySearchTree: the three deletion cases");
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        fill(bst, 50, 30, 70, 20, 40, 60, 80, 65);
        System.out.print(bst.render());
        Check.that("duplicate 40 is rejected", !bst.insert(40));
        Check.that("search(60)", bst.search(60));
        Check.that("min and max", bst.findMin() + ", " + bst.findMax(), "20, 80");
        Check.that("range(35, 65)", bst.range(35, 65), "[40 -> 50 -> 60 -> 65]");
        Check.that("delete(20), a leaf", bst.delete(20));
        Check.that("delete(60), one child", bst.delete(60));
        Check.that("delete(50), two children", bst.delete(50));
        Check.that("the successor 65 is the new root", bst.getRoot(), 65);
        Check.that("inorder is still sorted", bst.inorder(), "[30 -> 40 -> 65 -> 70 -> 80]");
        Check.that("delete(999) reports a missing key", !bst.delete(999));
        Check.fails("findMin() on empty tree", NoSuchElementException.class,
                () -> new BinarySearchTree<Integer>().findMin());

        Check.section("AVLTree against BinarySearchTree: inserting 1, 2, 3, ... 1023");
        BinarySearchTree<Integer> plain = new BinarySearchTree<>();
        AVLTree<Integer> balanced = new AVLTree<>();
        for (int i = 1; i <= 1023; i++) {
            plain.insert(i);
            balanced.insert(i);
        }
        Check.that("BinarySearchTree height", plain.height(), 1023);
        Check.that("AVLTree height", balanced.height(), 10);
        Check.that("AVL balance holds at every node", balanced.verifyInvariant());

        Check.section("HeapTree");
        int[] values = {35, 12, 48, 5, 27, 60, 19};
        HeapTree min = new HeapTree(HeapTree.Order.MIN);
        min.buildHeap(values);
        System.out.println("  " + min);
        Check.that("level order", min.levelOrder(), "[5 -> 12 -> 19 -> 35 -> 27 -> 60 -> 48]");
        Check.that("preorder", min.preorder(), "[5 -> 12 -> 35 -> 27 -> 19 -> 60 -> 48]");
        Check.that("inorder", min.inorder(), "[35 -> 12 -> 27 -> 5 -> 60 -> 19 -> 48]");
        Check.that("postorder", min.postorder(), "[35 -> 27 -> 12 -> 60 -> 48 -> 19 -> 5]");
        Check.that("min-heap drains in ascending order", drain(min), "[5, 12, 19, 27, 35, 48, 60]");
        HeapTree max = new HeapTree(HeapTree.Order.MAX);
        for (int value : values) {
            max.insert(value);
        }
        Check.that("max-heap drains in descending order", drain(max), "[60, 48, 35, 27, 19, 12, 5]");
        Check.fails("extractRoot() on empty heap", NoSuchElementException.class, max::extractRoot);
    }

    @SafeVarargs
    private static <T> void fill(LinkedTree<T> tree, T... values) {
        for (T value : values) {
            tree.insert(value);
        }
    }

    private static String drain(HeapTree heap) {
        int[] drained = new int[heap.size()];
        for (int i = 0; i < drained.length; i++) {
            drained[i] = heap.extractRoot();
        }
        return Arrays.toString(drained);
    }
}
