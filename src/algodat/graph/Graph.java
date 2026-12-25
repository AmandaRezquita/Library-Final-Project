package algodat.graph;

import algodat.linkedlist.SinglyLinkedList;

/**
 * Graph with a fixed number of vertices, numbered from 0, stored as adjacency lists plus a list in
 * which every edge appears once. Directed or undirected, weighted or unweighted: all four
 * combinations are supported.
 */
public final class Graph {
    private final boolean directed;
    private final boolean weighted;
    private final SinglyLinkedList<Edge>[] adjacency;
    private final SinglyLinkedList<Edge> edges = new SinglyLinkedList<>();
    private final String[] labels;

    /**
     * Creates a graph without edges.
     *
     * @param vertices number of vertices, greater than zero
     * @param directed whether edges have a direction
     * @param weighted whether edges carry weights
     */
    public Graph(int vertices, boolean directed, boolean weighted) {
        if (vertices <= 0) {
            throw new IllegalArgumentException("vertices must be positive, got " + vertices);
        }
        this.directed = directed;
        this.weighted = weighted;
        this.adjacency = newLists(vertices);
        this.labels = new String[vertices];
        for (int v = 0; v < vertices; v++) {
            adjacency[v] = new SinglyLinkedList<>();
            labels[v] = String.valueOf(v);
        }
    }

    /**
     * Adds an edge to an unweighted graph.
     *
     * @param source start vertex
     * @param destination end vertex
     * @throws IllegalStateException if the graph is weighted
     */
    public void addEdge(int source, int destination) {
        if (weighted) {
            throw new IllegalStateException("weighted graph: use addEdge(source, destination, weight)");
        }
        store(source, destination, 1);
    }

    /**
     * Adds an edge to a weighted graph.
     *
     * @param source start vertex
     * @param destination end vertex
     * @param weight finite cost, which may be negative
     * @throws IllegalStateException if the graph is unweighted
     */
    public void addEdge(int source, int destination, double weight) {
        if (!weighted) {
            throw new IllegalStateException("unweighted graph: use addEdge(source, destination)");
        }
        store(source, destination, weight);
    }

    /**
     * Edges leaving a vertex, each oriented away from it. The view is read-only.
     *
     * @param vertex vertex number
     * @return outgoing edges in insertion order
     */
    public Iterable<Edge> neighbors(int vertex) {
        SinglyLinkedList<Edge> list = adjacency[requireVertex(vertex)];
        return list::iterator;
    }

    /**
     * Number of edges leaving a vertex.
     *
     * @param vertex vertex number
     * @return the out-degree; an undirected self-loop counts once
     */
    public int degree(int vertex) {
        return adjacency[requireVertex(vertex)].getLength();
    }

    /** {@return every edge exactly once, in insertion order, as a read-only view} */
    public Iterable<Edge> edges() {
        return edges::iterator;
    }

    /** {@return the number of vertices} */
    public int getVertexCount() {
        return adjacency.length;
    }

    /** {@return the number of edges; an undirected edge counts once} */
    public int getEdgeCount() {
        return edges.getLength();
    }

    /** {@return whether edges have a direction} */
    public boolean isDirected() {
        return directed;
    }

    /** {@return whether edges carry weights} */
    public boolean isWeighted() {
        return weighted;
    }

    /**
     * Gives a vertex a readable name.
     *
     * @param vertex vertex number
     * @param label name used when printing
     */
    public void setLabel(int vertex, String label) {
        labels[requireVertex(vertex)] = label;
    }

    /**
     * Name of a vertex.
     *
     * @param vertex vertex number
     * @return its label, or its number if none was set
     */
    public String getLabel(int vertex) {
        return labels[requireVertex(vertex)];
    }

    /** Prints one adjacency line per vertex. */
    public void printGraph() {
        System.out.print(this);
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder(directed ? "Directed" : "Undirected")
                .append(weighted ? ", weighted" : ", unweighted")
                .append(" graph: ").append(getVertexCount()).append(" vertices, ")
                .append(getEdgeCount()).append(" edges\n");
        for (int v = 0; v < adjacency.length; v++) {
            text.append("  ").append(labels[v]).append(':');
            for (Edge edge : adjacency[v]) {
                text.append(' ').append(labels[edge.destination()]);
                if (weighted) {
                    text.append('(').append(number(edge.weight())).append(')');
                }
            }
            text.append('\n');
        }
        return text.toString();
    }

    /** Formats a weight without a useless ".0". */
    static String number(double value) {
        return value == Math.rint(value) && Math.abs(value) < 1e15
                ? String.valueOf((long) value) : String.valueOf(value);
    }

    /** Validates a vertex number and returns it. */
    int requireVertex(int vertex) {
        if (vertex < 0 || vertex >= adjacency.length) {
            throw new IndexOutOfBoundsException("vertex " + vertex + ", vertices " + adjacency.length);
        }
        return vertex;
    }

    private void store(int source, int destination, double weight) {
        requireVertex(source);
        requireVertex(destination);
        Edge edge = new Edge(source, destination, weight);
        edges.append(edge);
        adjacency[source].append(edge);
        if (!directed && source != destination) {
            adjacency[destination].append(edge.reversed());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"}) // Java cannot create generic arrays directly
    private static SinglyLinkedList<Edge>[] newLists(int count) {
        return (SinglyLinkedList<Edge>[]) new SinglyLinkedList[count];
    }
}
