package algodat.graph;

import algodat.linkedlist.SinglyLinkedList;
import algodat.queue.PriorityNode;
import algodat.queue.PriorityQueue;
import java.util.Arrays;

/** Dijkstra's single-source shortest paths on graphs without negative weights. */
public final class Dijkstra {

    private Dijkstra() {
    }

    /**
     * Computes the shortest path from one vertex to every other vertex.
     *
     * @param graph any graph; every edge of an unweighted graph costs 1
     * @param source start vertex
     * @return distances and paths
     * @throws IllegalArgumentException if an edge has a negative weight
     */
    public static Result shortestPaths(Graph graph, int source) {
        graph.requireVertex(source);
        for (Edge edge : graph.edges()) {
            if (edge.weight() < 0) {
                throw new IllegalArgumentException("Dijkstra cannot handle the negative edge " + edge);
            }
        }
        int count = graph.getVertexCount();
        double[] distance = new double[count];
        int[] previous = new int[count];
        Arrays.fill(distance, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distance[source] = 0;

        PriorityQueue<Integer> queue = new PriorityQueue<>();
        queue.enqueue(source, 0);
        while (!queue.isEmpty()) {
            PriorityNode<Integer> entry = queue.dequeueNode();
            int vertex = entry.getData();
            if (entry.getPriority() > distance[vertex]) {
                continue; // stale: a shorter way was found after this entry had been queued
            }
            for (Edge edge : graph.neighbors(vertex)) {
                double candidate = distance[vertex] + edge.weight();
                if (candidate < distance[edge.destination()]) {
                    distance[edge.destination()] = candidate;
                    previous[edge.destination()] = vertex;
                    queue.enqueue(edge.destination(), candidate);
                }
            }
        }
        return new Result(graph, source, distance, previous);
    }

    /** Shortest-path tree of one source vertex. */
    public static final class Result {
        private final Graph graph;
        private final int source;
        private final double[] distance;
        private final int[] previous;

        private Result(Graph graph, int source, double[] distance, int[] previous) {
            this.graph = graph;
            this.source = source;
            this.distance = distance;
            this.previous = previous;
        }

        /**
         * Length of the shortest path to a vertex.
         *
         * @param vertex target vertex
         * @return the distance, or positive infinity if there is no path
         */
        public double distanceTo(int vertex) {
            return distance[graph.requireVertex(vertex)];
        }

        /**
         * Tests reachability.
         *
         * @param vertex target vertex
         * @return whether a path exists
         */
        public boolean isReachable(int vertex) {
            return distanceTo(vertex) < Double.POSITIVE_INFINITY;
        }

        /**
         * Reconstructs the shortest path to a vertex.
         *
         * @param vertex target vertex
         * @return vertices from the source to the target, or an empty list if there is no path
         */
        public SinglyLinkedList<Integer> pathTo(int vertex) {
            SinglyLinkedList<Integer> path = new SinglyLinkedList<>();
            if (isReachable(vertex)) {
                for (int v = vertex; v != -1; v = previous[v]) {
                    path.prepend(v);
                }
            }
            return path;
        }

        /** Prints distance and path for every vertex. */
        public void printResults() {
            System.out.println("Shortest paths from " + graph.getLabel(source));
            for (int v = 0; v < distance.length; v++) {
                if (!isReachable(v)) {
                    System.out.printf("  %-14s unreachable%n", graph.getLabel(v));
                    continue;
                }
                StringBuilder route = new StringBuilder();
                for (int step : pathTo(v)) {
                    route.append(route.length() == 0 ? "" : " > ").append(graph.getLabel(step));
                }
                System.out.printf("  %-14s %5s   %s%n", graph.getLabel(v), Graph.number(distance[v]), route);
            }
        }
    }
}
