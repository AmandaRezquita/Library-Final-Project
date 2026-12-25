package algodat.graph;

/**
 * Immutable connection between two vertices, ordered by weight. Vertex numbers break ties, so the
 * order is consistent with {@code equals}.
 *
 * @param source start vertex
 * @param destination end vertex
 * @param weight cost of the edge; 1 in unweighted graphs
 */
public record Edge(int source, int destination, double weight) implements Comparable<Edge> {

    /** Rejects weights that cannot be ordered or added up. */
    public Edge {
        if (!Double.isFinite(weight)) {
            throw new IllegalArgumentException("weight must be finite, got " + weight);
        }
    }

    /** {@return the same edge seen from the other end} */
    public Edge reversed() {
        return new Edge(destination, source, weight);
    }

    @Override
    public int compareTo(Edge other) {
        int result = Double.compare(weight, other.weight);
        if (result == 0) {
            result = Integer.compare(source, other.source);
        }
        return result != 0 ? result : Integer.compare(destination, other.destination);
    }
}
