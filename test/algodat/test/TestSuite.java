package algodat.test;

import algodat.graph.CycleDetection;
import algodat.graph.Dijkstra;
import algodat.graph.Edge;
import algodat.graph.Graph;
import algodat.graph.GraphTraversal;
import algodat.graph.MST;
import algodat.linkedlist.CircularDoublyLinkedList;
import algodat.linkedlist.CircularSinglyLinkedList;
import algodat.linkedlist.DoublyLinkedList;
import algodat.linkedlist.LinkedList;
import algodat.linkedlist.SinglyLinkedList;
import algodat.queue.CircularArrayQueue;
import algodat.queue.DoublyLinkedQueue;
import algodat.queue.LinkedQueue;
import algodat.queue.PriorityQueue;
import algodat.queue.Queue;
import algodat.sorting.BubbleSort;
import algodat.sorting.InsertionSort;
import algodat.sorting.MergeSort;
import algodat.sorting.QuickSort;
import algodat.sorting.SelectionSort;
import algodat.stack.InfixToPostfix;
import algodat.stack.LinkedStack;
import algodat.tree.AVLTree;
import algodat.tree.BinarySearchTree;
import algodat.tree.BinaryTree;
import algodat.tree.HeapTree;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.TreeSet;
import java.util.function.Supplier;

/**
 * Dependency-free test suite. Most tests are differential: thousands of random operations run on an
 * Algodat structure and on a trusted oracle (a java.util collection or a brute-force algorithm), and
 * both must agree after every step. The random seed is fixed, so every run is identical.
 */
public final class TestSuite {
    private static long assertions;

    private interface Test {
        void run(Random random);
    }

    private TestSuite() {
    }

    public static void main(String[] args) {
        String[] names = {
            "lists: random CRUD vs ArrayList", "lists: null values and guards",
            "sorting: random input vs List.sort", "sorting: every permutation of 7 elements",
            "sorting: no quadratic trap in QuickSort", "stack: random operations vs ArrayDeque",
            "expressions: random trees vs direct evaluation", "queues: random operations vs ArrayDeque",
            "priority queue: order and FIFO ties", "binary tree: shape vs array model",
            "search trees: random operations vs TreeSet", "AVL: height bound on 100,000 sorted keys",
            "trees: 200,000 levels without stack overflow", "heap: random operations vs sorted list",
            "cycles: vs brute-force reachability", "MST: Kruskal = Prim = exhaustive search",
            "Dijkstra: distances and paths vs Floyd-Warshall", "topological order: every edge points forward"
        };
        Test[] tests = {
            TestSuite::listsAgainstArrayList, TestSuite::listGuards,
            TestSuite::sortingRandom, TestSuite::sortingPermutations,
            TestSuite::quickSortTraps, TestSuite::stack,
            TestSuite::expressions, TestSuite::queues,
            TestSuite::priorityQueue, TestSuite::binaryTree,
            TestSuite::searchTrees, TestSuite::avlHeight,
            TestSuite::deepTrees, TestSuite::heap,
            TestSuite::cycles, TestSuite::spanningTrees,
            TestSuite::shortestPaths, TestSuite::topologicalOrder
        };
        int failed = 0;
        long total = 0;
        for (int i = 0; i < tests.length; i++) {
            assertions = 0;
            String result = "PASS";
            try {
                tests[i].run(new Random(20261225L + i));
            } catch (AssertionError | RuntimeException | StackOverflowError e) {
                result = "FAIL  " + e;
                failed++;
            }
            total += assertions;
            System.out.printf("%-50s %,10d assertions  %s%n", names[i], assertions, result);
        }
        System.out.printf("TESTS: %d passed, %d failed, %,d assertions%n", tests.length - failed, failed, total);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---- linked lists ------------------------------------------------------------------------

    private static List<Supplier<LinkedList<Integer>>> listTypes() {
        return List.of(SinglyLinkedList::new, CircularSinglyLinkedList::new,
                DoublyLinkedList::new, CircularDoublyLinkedList::new);
    }

    private static void listsAgainstArrayList(Random random) {
        for (Supplier<LinkedList<Integer>> type : listTypes()) {
            for (int round = 0; round < 60; round++) {
                LinkedList<Integer> list = type.get();
                List<Integer> model = new ArrayList<>();
                for (int step = 0; step < 200; step++) {
                    int value = random.nextInt(20);
                    int size = model.size();
                    switch (random.nextInt(size == 0 ? 3 : 11)) {
                        case 0 -> {
                            list.append(value);
                            model.add(value);
                        }
                        case 1 -> {
                            list.prepend(value);
                            model.add(0, value);
                        }
                        case 2 -> {
                            int index = random.nextInt(size + 1);
                            list.insert(index, value);
                            model.add(index, value);
                        }
                        case 3 -> same(list.removeFirst(), model.remove(0));
                        case 4 -> same(list.removeLast(), model.remove(size - 1));
                        case 5 -> {
                            int index = random.nextInt(size);
                            same(list.remove(index), model.remove(index));
                        }
                        case 6 -> {
                            int index = random.nextInt(size);
                            same(list.set(index, value), model.set(index, value));
                        }
                        case 7 -> same(list.removeValue(value), model.remove((Integer) value));
                        case 8 -> same(list.indexOf(value), model.indexOf(value));
                        case 9 -> {
                            list.reverse();
                            Collections.reverse(model);
                        }
                        default -> {
                            int index = random.nextInt(size);
                            same(list.get(index), model.get(index));
                        }
                    }
                    same(toList(list), model);
                    same(list.getLength(), model.size());
                    check(list.verifyInvariant());
                    if (list instanceof DoublyLinkedList<Integer> doubly && step % 10 == 0) {
                        checkBackwards(doubly, model);
                    }
                }
            }
        }
    }

    private static void checkBackwards(DoublyLinkedList<Integer> list, List<Integer> model) {
        var node = list.getTail();
        for (int i = model.size() - 1; i >= 0; i--) {
            same(node.getData(), model.get(i));
            node = node.getPrev();
        }
    }

    private static void listGuards(Random random) {
        for (Supplier<LinkedList<Integer>> type : listTypes()) {
            LinkedList<Integer> list = type.get();
            check(list.verifyInvariant());
            raises(NoSuchElementException.class, list::removeFirst);
            raises(NoSuchElementException.class, list::removeLast);
            raises(NoSuchElementException.class, () -> list.iterator().next());
            for (int index : new int[] {-1, 0}) {
                raises(IndexOutOfBoundsException.class, () -> list.get(index));
                raises(IndexOutOfBoundsException.class, () -> list.set(index, 1));
                raises(IndexOutOfBoundsException.class, () -> list.remove(index));
            }
            raises(IndexOutOfBoundsException.class, () -> list.insert(1, 1));
            raises(IndexOutOfBoundsException.class, () -> list.insert(-1, 1));
            list.append(null);
            list.append(5);
            same(list.indexOf(null), 0);
            same(list.get(0), null);
            check(list.removeValue(null));
            same(toList(list), List.of(5));
            raises(IndexOutOfBoundsException.class, () -> list.insert(-1, 1));
            raises(IndexOutOfBoundsException.class, () -> list.insert(2, 1));
            list.clear();
            check(list.isEmpty() && list.verifyInvariant());
        }
    }

    // ---- sorting -----------------------------------------------------------------------------

    private interface Sorter {
        <T> void sort(LinkedList<T> list, Comparator<? super T> order);
    }

    private static final Sorter[] SORTERS = {
        BubbleSort::sort, SelectionSort::sort, InsertionSort::sort, MergeSort::sort, QuickSort::sort
    };

    /** The key is value / 10, so the last digit exposes any algorithm that is not stable. */
    private static void sortAndCompare(List<Integer> input) {
        Comparator<Integer> byKey = Comparator.comparingInt(v -> v / 10);
        List<Integer> expected = new ArrayList<>(input);
        expected.sort(byKey);
        for (Sorter sorter : SORTERS) {
            for (Supplier<LinkedList<Integer>> type : listTypes()) {
                LinkedList<Integer> list = type.get();
                input.forEach(list::append);
                sorter.sort(list, byKey);
                same(toList(list), expected);
                check(list.verifyInvariant());
            }
        }
    }

    private static void sortingRandom(Random random) {
        for (int round = 0; round < 400; round++) {
            int bound = random.nextBoolean() ? 50 : 10000;
            List<Integer> input = new ArrayList<>();
            for (int i = random.nextInt(60); i > 0; i--) {
                input.add(random.nextInt(bound));
            }
            sortAndCompare(input);
        }
    }

    private static void sortingPermutations(Random random) {
        permute(new ArrayList<>(List.of(10, 20, 21, 30, 40, 41, 50)), 0);
    }

    private static void permute(List<Integer> values, int from) {
        if (from == values.size()) {
            sortAndCompare(values);
            return;
        }
        for (int i = from; i < values.size(); i++) {
            Collections.swap(values, from, i);
            permute(values, from + 1);
            Collections.swap(values, from, i);
        }
    }

    private static void quickSortTraps(Random random) {
        int n = 20000;
        for (int trap = 0; trap < 3; trap++) {
            SinglyLinkedList<Integer> list = new SinglyLinkedList<>();
            for (int i = 0; i < n; i++) {
                list.append(trap == 0 ? i : trap == 1 ? n - i : i % 3);
            }
            long[] calls = new long[1];
            QuickSort.sort(list, (Integer a, Integer b) -> {
                calls[0]++;
                return a.compareTo(b);
            });
            check(calls[0] < 3L * n * 15);
            check(isAscending(toList(list)));
        }
    }

    // ---- stack and expressions ---------------------------------------------------------------

    private static void stack(Random random) {
        LinkedStack<Integer> stack = new LinkedStack<>();
        ArrayDeque<Integer> model = new ArrayDeque<>();
        raises(NoSuchElementException.class, stack::pop);
        raises(NoSuchElementException.class, stack::peek);
        for (int step = 0; step < 20000; step++) {
            if (model.isEmpty() || random.nextInt(100) < 52) {
                stack.push(step);
                model.push(step);
            } else {
                same(stack.peek(), model.peek());
                same(stack.pop(), model.pop());
            }
            same(stack.size(), model.size());
        }
    }

    /** Builds a random expression as text and computes its value at the same time. */
    private static double randomExpression(Random random, int depth, StringBuilder text) {
        if (depth == 0 || random.nextInt(5) == 0) {
            int value = random.nextInt(9) + 1;
            text.append(value);
            return value;
        }
        if (random.nextInt(6) == 0) {
            text.append("-(");
            double value = randomExpression(random, depth - 1, text);
            text.append(')');
            return -value;
        }
        char operator = "+-*/".charAt(random.nextInt(4));
        text.append('(');
        double left = randomExpression(random, depth - 1, text);
        text.append(random.nextBoolean() ? ")" + operator + "(" : ") " + operator + " (");
        StringBuilder rightText = new StringBuilder();
        double right = randomExpression(random, depth - 1, rightText);
        if (operator == '/' && right == 0) {
            rightText = new StringBuilder("4");
            right = 4;
        }
        text.append(rightText).append(')');
        return switch (operator) {
            case '+' -> left + right;
            case '-' -> left - right;
            case '*' -> left * right;
            default -> left / right;
        };
    }

    private static void expressions(Random random) {
        for (int round = 0; round < 5000; round++) {
            StringBuilder text = new StringBuilder();
            double expected = randomExpression(random, 5, text);
            same(InfixToPostfix.evaluate(text.toString()), expected);
        }
        // Without parentheses, precedence and associativity decide.
        same(InfixToPostfix.toPostfix("a-b-c"), "a b - c -");
        same(InfixToPostfix.toPostfix("a^b^c"), "a b c ^ ^");
        same(InfixToPostfix.toPostfix("a+b*c^d-e/f"), "a b c d ^ * + e f / -");
        same(InfixToPostfix.toPostfix("-a^b"), "a b ^ ~");
        same(InfixToPostfix.toPostfix("a*-b+c"), "a b ~ * c +");
        same(InfixToPostfix.toPostfix("--a"), "a ~ ~");
        same(InfixToPostfix.evaluate("2*3%4+10/4"), 4.5);
        for (String bad : new String[] {"", " ", "(", ")", "1+", "*1", "1 2", "a(b)", "(1)(2)", "1..2", "5.", "#"}) {
            raises(IllegalArgumentException.class, () -> InfixToPostfix.toPostfix(bad));
        }
        raises(IllegalArgumentException.class, () -> InfixToPostfix.toPostfix(null));
        raises(IllegalArgumentException.class, () -> InfixToPostfix.evaluatePostfix("1 +"));
        raises(IllegalArgumentException.class, () -> InfixToPostfix.evaluatePostfix("1 2"));
        raises(IllegalArgumentException.class, () -> InfixToPostfix.evaluate("x + 1"));
        raises(ArithmeticException.class, () -> InfixToPostfix.evaluate("1 % 0"));
    }

    // ---- queues ------------------------------------------------------------------------------

    private static void queues(Random random) {
        int capacity = 7;
        List<Queue<Integer>> queues = List.of(new LinkedQueue<>(), new DoublyLinkedQueue<>(),
                new CircularArrayQueue<>(capacity));
        for (Queue<Integer> queue : queues) {
            ArrayDeque<Integer> model = new ArrayDeque<>();
            raises(NoSuchElementException.class, queue::dequeue);
            raises(NoSuchElementException.class, queue::peek);
            for (int step = 0; step < 20000; step++) {
                if (random.nextBoolean() && model.size() < capacity) {
                    queue.enqueue(step);
                    model.add(step);
                } else if (!model.isEmpty()) {
                    same(queue.peek(), model.peek());
                    same(queue.dequeue(), model.remove());
                }
                same(queue.size(), model.size());
            }
            queue.clear();
            check(queue.isEmpty());
        }
        CircularArrayQueue<Integer> full = new CircularArrayQueue<>(1);
        check(full.offer(1));
        check(!full.offer(2));
        raises(IllegalStateException.class, () -> full.enqueue(2));
        raises(IllegalArgumentException.class, () -> new CircularArrayQueue<>(0));

        DoublyLinkedQueue<Integer> deque = new DoublyLinkedQueue<>();
        ArrayDeque<Integer> model = new ArrayDeque<>();
        raises(NoSuchElementException.class, deque::dequeueRear);
        for (int step = 0; step < 20000; step++) {
            switch (random.nextInt(model.isEmpty() ? 2 : 4)) {
                case 0 -> {
                    deque.enqueue(step);
                    model.addLast(step);
                }
                case 1 -> {
                    deque.enqueueFront(step);
                    model.addFirst(step);
                }
                case 2 -> same(deque.dequeue(), model.removeFirst());
                default -> {
                    same(deque.peekRear(), model.peekLast());
                    same(deque.dequeueRear(), model.removeLast());
                }
            }
        }
    }

    private static void priorityQueue(Random random) {
        record Task(int priority, int arrival) {
        }
        Comparator<Task> order = Comparator.comparingInt(Task::priority).thenComparingInt(Task::arrival);
        PriorityQueue<Task> queue = new PriorityQueue<>();
        java.util.PriorityQueue<Task> model = new java.util.PriorityQueue<>(order);
        raises(NoSuchElementException.class, queue::dequeue);
        raises(IllegalArgumentException.class, () -> queue.enqueue(null, Double.NaN));
        for (int step = 0; step < 50000; step++) {
            if (model.isEmpty() || random.nextInt(100) < 55) {
                Task task = new Task(random.nextInt(20), step);
                queue.enqueue(task, task.priority());
                model.add(task);
            } else {
                same((int) queue.peekPriority(), model.peek().priority());
                same(queue.dequeue(), model.remove());
            }
            same(queue.size(), model.size());
        }
    }

    // ---- trees -------------------------------------------------------------------------------

    private static void binaryTree(Random random) {
        BinaryTree<Integer> tree = new BinaryTree<>();
        List<Integer> model = new ArrayList<>();
        same(tree.height(), 0);
        for (int i = 0; i < 300; i++) {
            tree.insert(i);
            model.add(i);
            same(toList(tree.levelOrder()), model);
            for (int order = 0; order < 3; order++) {
                List<Integer> expected = new ArrayList<>();
                walk(model.size(), 0, order, expected);
                same(toList(order == 0 ? tree.preorder() : order == 1 ? tree.inorder() : tree.postorder()), expected);
            }
            same(tree.height(), 32 - Integer.numberOfLeadingZeros(i + 1));
        }
    }

    private static void walk(int size, int i, int order, List<Integer> out) {
        if (i < size) {
            if (order == 0) {
                out.add(i);
            }
            walk(size, 2 * i + 1, order, out);
            if (order == 1) {
                out.add(i);
            }
            walk(size, 2 * i + 2, order, out);
            if (order == 2) {
                out.add(i);
            }
        }
    }

    private static void searchTrees(Random random) {
        for (int round = 0; round < 60; round++) {
            BinarySearchTree<Integer> tree = round % 2 == 0 ? new BinarySearchTree<>() : new AVLTree<>();
            TreeSet<Integer> model = new TreeSet<>();
            raises(NoSuchElementException.class, tree::findMin);
            raises(NoSuchElementException.class, tree::findMax);
            for (int step = 0; step < 500; step++) {
                int key = random.nextInt(80);
                if (random.nextInt(100) < 55) {
                    same(tree.insert(key), model.add(key));
                } else {
                    same(tree.delete(key), model.remove(key));
                }
                same(tree.search(key), model.contains(key));
                same(toList(tree.inorder()), new ArrayList<>(model));
                same(tree.size(), model.size());
                check(tree.verifyInvariant());
                if (!model.isEmpty()) {
                    same(tree.findMin(), model.first());
                    same(tree.findMax(), model.last());
                    int low = random.nextInt(80);
                    int high = low + random.nextInt(40);
                    same(toList(tree.range(low, high)), new ArrayList<>(model.subSet(low, true, high, true)));
                }
            }
        }
    }

    private static void avlHeight(Random random) {
        AVLTree<Integer> tree = new AVLTree<>();
        for (int i = 0; i < 100000; i++) {
            tree.insert(i);
        }
        check(tree.verifyInvariant());
        check(tree.height() <= 1.4405 * Math.log(100002) / Math.log(2));
        for (int i = 0; i < 100000; i += 2) {
            tree.delete(i);
        }
        check(tree.verifyInvariant());
        same(tree.size(), 50000);
    }

    /** Builds a degenerate tree by hand, because inserting sorted keys would take O(n^2) time. */
    private static void deepTrees(Random random) {
        int depth = 200000;
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        tree.insert(0);
        var node = tree.getRoot();
        for (int i = 1; i < depth; i++) {
            node.setRight(new algodat.tree.TreeNode<>(i));
            node = node.getRight();
        }
        same(tree.height(), depth);
        same(tree.preorder().getLength(), depth);
        same(tree.postorder().getHead().getData(), depth - 1);
        same(tree.levelOrder().getLength(), depth);
        check(isAscending(toList(tree.inorder())));
        check(tree.search(depth - 1));
    }

    private static void heap(Random random) {
        for (HeapTree.Order order : HeapTree.Order.values()) {
            HeapTree heap = new HeapTree(order);
            raises(NoSuchElementException.class, heap::peek);
            Comparator<Integer> rootFirst = order == HeapTree.Order.MIN
                    ? Comparator.naturalOrder() : Comparator.reverseOrder();
            java.util.PriorityQueue<Integer> model = new java.util.PriorityQueue<>(rootFirst);
            for (int step = 0; step < 5000; step++) {
                if (random.nextInt(500) == 0) {
                    int[] values = random.ints(random.nextInt(100), -50, 50).toArray();
                    int[] before = values.clone();
                    heap.buildHeap(values);
                    check(Arrays.equals(values, before));
                    model.clear();
                    Arrays.stream(values).forEach(model::add);
                } else if (model.isEmpty() || random.nextInt(100) < 55) {
                    int value = random.nextInt();
                    heap.insert(value);
                    model.add(value);
                } else {
                    same(heap.peek(), model.peek());
                    same(heap.extractRoot(), model.remove());
                }
                same(heap.size(), model.size());
                check(heap.verifyInvariant());
            }
        }
    }

    // ---- graphs ------------------------------------------------------------------------------

    private static Graph randomGraph(Random random, int vertices, int edges, boolean directed, int maxWeight) {
        Graph graph = new Graph(vertices, directed, true);
        for (int i = 0; i < edges; i++) {
            graph.addEdge(random.nextInt(vertices), random.nextInt(vertices), random.nextInt(maxWeight + 1));
        }
        return graph;
    }

    private static void cycles(Random random) {
        for (int round = 0; round < 6000; round++) {
            int n = 1 + random.nextInt(7);
            boolean directed = round % 2 == 0;
            Graph graph = randomGraph(random, n, random.nextInt(n + 2), directed, 9);
            boolean expected;
            if (directed) {
                boolean[][] reach = new boolean[n][n];
                for (Edge e : graph.edges()) {
                    reach[e.source()][e.destination()] = true;
                }
                for (int k = 0; k < n; k++) {
                    for (int i = 0; i < n; i++) {
                        for (int j = 0; j < n; j++) {
                            reach[i][j] |= reach[i][k] && reach[k][j];
                        }
                    }
                }
                expected = false;
                for (int v = 0; v < n; v++) {
                    expected |= reach[v][v];
                }
            } else {
                // A forest has exactly (vertices - components) edges; more edges mean a cycle.
                expected = graph.getEdgeCount() > n - countComponents(graph);
            }
            SinglyLinkedList<Integer> cycle = CycleDetection.findCycle(graph);
            same(!cycle.isEmpty(), expected);
            same(CycleDetection.hasCycle(graph), expected);
            if (expected) {
                List<Integer> path = toList(cycle);
                same(path.get(0), path.get(path.size() - 1));
                for (int i = 1; i < path.size(); i++) {
                    check(cheapestEdge(graph, path.get(i - 1), path.get(i)) < Double.POSITIVE_INFINITY);
                }
                same(new TreeSet<>(path).size(), path.size() - 1);
            }
        }
    }

    private static int countComponents(Graph graph) {
        TreeSet<Integer> remaining = new TreeSet<>();
        for (int v = 0; v < graph.getVertexCount(); v++) {
            remaining.add(v);
        }
        int components = 0;
        while (!remaining.isEmpty()) {
            components++;
            List<Integer> visited = toList(GraphTraversal.breadthFirst(graph, remaining.first()));
            List<Integer> byDepth = toList(GraphTraversal.depthFirst(graph, remaining.first()));
            same(new TreeSet<>(byDepth), new TreeSet<>(visited));
            remaining.removeAll(visited);
        }
        return components;
    }

    private static double cheapestEdge(Graph graph, int from, int to) {
        double best = Double.POSITIVE_INFINITY;
        for (Edge edge : graph.neighbors(from)) {
            if (edge.destination() == to) {
                best = Math.min(best, edge.weight());
            }
        }
        return best;
    }

    private static void spanningTrees(Random random) {
        for (int round = 0; round < 1500; round++) {
            int n = 1 + random.nextInt(6);
            Graph graph = randomGraph(random, n, random.nextInt(10), false, 20);
            List<Edge> edges = new ArrayList<>();
            graph.edges().forEach(edges::add);
            int needed = n - countComponents(graph);
            double best = Double.POSITIVE_INFINITY;
            for (int subset = 0; subset < 1 << edges.size(); subset++) {
                if (Integer.bitCount(subset) != needed) {
                    continue;
                }
                Graph candidate = new Graph(n, false, true);
                for (int i = 0; i < edges.size(); i++) {
                    if ((subset >> i & 1) == 1) {
                        candidate.addEdge(edges.get(i).source(), edges.get(i).destination(), edges.get(i).weight());
                    }
                }
                if (!CycleDetection.hasCycle(candidate)) {
                    best = Math.min(best, MST.totalWeight(candidate.edges()));
                }
            }
            same(MST.kruskal(graph).getLength(), needed);
            same(MST.prim(graph).getLength(), needed);
            same(MST.totalWeight(MST.kruskal(graph)), best);
            same(MST.totalWeight(MST.prim(graph)), best);
        }
        for (int round = 0; round < 200; round++) {
            Graph graph = randomGraph(random, 80, 300, false, 1000);
            same(MST.totalWeight(MST.kruskal(graph)), MST.totalWeight(MST.prim(graph)));
        }
    }

    private static void shortestPaths(Random random) {
        for (int round = 0; round < 400; round++) {
            int n = 1 + random.nextInt(15);
            Graph graph = randomGraph(random, n, random.nextInt(3 * n), round % 2 == 0, 30);
            double[][] distance = new double[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    distance[i][j] = i == j ? 0 : cheapestEdge(graph, i, j);
                }
            }
            for (int k = 0; k < n; k++) {
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        distance[i][j] = Math.min(distance[i][j], distance[i][k] + distance[k][j]);
                    }
                }
            }
            for (int source = 0; source < n; source++) {
                Dijkstra.Result result = Dijkstra.shortestPaths(graph, source);
                for (int target = 0; target < n; target++) {
                    same(result.distanceTo(target), distance[source][target]);
                    List<Integer> path = toList(result.pathTo(target));
                    same(path.isEmpty(), !result.isReachable(target));
                    if (!path.isEmpty()) {
                        double length = 0;
                        for (int i = 1; i < path.size(); i++) {
                            length += cheapestEdge(graph, path.get(i - 1), path.get(i));
                        }
                        same(length, distance[source][target]);
                        same(path.get(0), source);
                        same(path.get(path.size() - 1), target);
                    }
                }
            }
        }
        Graph negative = new Graph(2, true, true);
        negative.addEdge(0, 1, -1);
        raises(IllegalArgumentException.class, () -> Dijkstra.shortestPaths(negative, 0));
        raises(IndexOutOfBoundsException.class, () -> Dijkstra.shortestPaths(negative, 2));
        raises(IllegalArgumentException.class, () -> MST.kruskal(negative));
        raises(IllegalArgumentException.class, () -> negative.addEdge(0, 1, Double.NaN));
    }

    private static void topologicalOrder(Random random) {
        for (int round = 0; round < 2000; round++) {
            int n = 1 + random.nextInt(10);
            Graph graph = randomGraph(random, n, random.nextInt(2 * n), true, 1);
            if (CycleDetection.hasCycle(graph)) {
                raises(IllegalArgumentException.class, () -> GraphTraversal.topologicalOrder(graph));
                continue;
            }
            List<Integer> order = toList(GraphTraversal.topologicalOrder(graph));
            same(order.size(), n);
            for (Edge edge : graph.edges()) {
                check(order.indexOf(edge.source()) < order.indexOf(edge.destination()));
            }
        }
    }

    // ---- assertions --------------------------------------------------------------------------

    private static <T> List<T> toList(Iterable<T> items) {
        List<T> copy = new ArrayList<>();
        items.forEach(copy::add);
        return copy;
    }

    private static boolean isAscending(List<Integer> values) {
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i - 1) > values.get(i)) {
                return false;
            }
        }
        return true;
    }

    private static void check(boolean condition) {
        assertions++;
        if (!condition) {
            throw new AssertionError("condition does not hold");
        }
    }

    private static void same(Object actual, Object expected) {
        assertions++;
        if (!java.util.Objects.equals(actual, expected)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    private static void raises(Class<? extends RuntimeException> type, Runnable action) {
        assertions++;
        try {
            action.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e)) {
                return;
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + e, e);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
