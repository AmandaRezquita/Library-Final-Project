package algodat.graph;

import algodat.linkedlist.SinglyLinkedList;
import algodat.queue.PriorityQueue;
import algodat.sorting.MergeSort;

/**
 * Minimum spanning trees. On a disconnected graph both algorithms return a minimum spanning forest.
 */
public final class MST {

    private MST() {
    }

    /**
     * Kruskal: sort all edges with {@link MergeSort}, then keep each edge that joins two components.
     *
     * @param graph undirected, weighted graph
     * @return the chosen edges in ascending weight order
     */
    public static SinglyLinkedList<Edge> kruskal(Graph graph) {
        requireUndirectedWeighted(graph);
        SinglyLinkedList<Edge> sorted = new SinglyLinkedList<>();
        for (Edge edge : graph.edges()) {
            sorted.append(edge);
        }
        MergeSort.sort(sorted);

        SinglyLinkedList<Edge> chosen = new SinglyLinkedList<>();
        DisjointSet components = new DisjointSet(graph.getVertexCount());
        for (Edge edge : sorted) {
            if (components.union(edge.source(), edge.destination())) {
                chosen.append(edge);
            }
        }
        return chosen;
    }

    /**
     * Prim: grow a tree from each unvisited vertex, always taking the cheapest edge that leaves it.
     * The frontier is an Algodat {@link PriorityQueue}.
     *
     * @param graph undirected, weighted graph
     * @return the chosen edges in the order in which the tree grew
     */
    public static SinglyLinkedList<Edge> prim(Graph graph) {
        requireUndirectedWeighted(graph);
        SinglyLinkedList<Edge> chosen = new SinglyLinkedList<>();
        boolean[] inTree = new boolean[graph.getVertexCount()];
        PriorityQueue<Edge> frontier = new PriorityQueue<>();
        for (int start = 0; start < inTree.length; start++) {
            if (inTree[start]) {
                continue;
            }
            visit(graph, start, inTree, frontier);
            while (!frontier.isEmpty()) {
                Edge edge = frontier.dequeue();
                if (!inTree[edge.destination()]) {
                    chosen.append(edge);
                    visit(graph, edge.destination(), inTree, frontier);
                }
            }
        }
        return chosen;
    }

    /**
     * Sums the weights of some edges.
     *
     * @param edges edges to add up
     * @return the total weight
     */
    public static double totalWeight(Iterable<Edge> edges) {
        double total = 0;
        for (Edge edge : edges) {
            total += edge.weight();
        }
        return total;
    }

    /**
     * Prints the edges of a spanning tree and its total weight.
     *
     * @param title heading, usually the algorithm name
     * @param graph graph that supplies the vertex labels
     * @param edges chosen edges
     */
    public static void printMST(String title, Graph graph, Iterable<Edge> edges) {
        System.out.println(title);
        for (Edge edge : edges) {
            System.out.printf("  %-14s -- %-14s %s%n", graph.getLabel(edge.source()),
                    graph.getLabel(edge.destination()), Graph.number(edge.weight()));
        }
        System.out.println("  total weight = " + Graph.number(totalWeight(edges)));
    }

    private static void visit(Graph graph, int vertex, boolean[] inTree, PriorityQueue<Edge> frontier) {
        inTree[vertex] = true;
        for (Edge edge : graph.neighbors(vertex)) {
            if (!inTree[edge.destination()]) {
                frontier.enqueue(edge, edge.weight());
            }
        }
    }

    private static void requireUndirectedWeighted(Graph graph) {
        if (graph.isDirected() || !graph.isWeighted()) {
            throw new IllegalArgumentException("a spanning tree needs an undirected, weighted graph");
        }
    }

    /** Union-find with path compression and union by rank: practically O(1) per operation. */
    private static final class DisjointSet {
        private final int[] parent;
        private final int[] rank;

        DisjointSet(int count) {
            parent = new int[count];
            rank = new int[count];
            for (int i = 0; i < count; i++) {
                parent[i] = i;
            }
        }

        int find(int item) {
            int root = item;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[item] != root) {
                int next = parent[item];
                parent[item] = root;
                item = next;
            }
            return root;
        }

        /** Joins two sets and reports whether they were separate before. */
        boolean union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return false;
            }
            if (rank[rootA] < rank[rootB]) {
                parent[rootA] = rootB;
            } else {
                parent[rootB] = rootA;
                if (rank[rootA] == rank[rootB]) {
                    rank[rootA]++;
                }
            }
            return true;
        }
    }
}
