package algodat.graph;

import algodat.linkedlist.SinglyLinkedList;
import algodat.queue.LinkedQueue;
import algodat.stack.LinkedStack;
import java.util.Iterator;

/** Systematic visits of everything reachable from a start vertex, and topological order. */
public final class GraphTraversal {

    private GraphTraversal() {
    }

    /**
     * Breadth-first search: nearest vertices first.
     *
     * @param graph any graph
     * @param start start vertex
     * @return reachable vertices in visiting order
     */
    public static SinglyLinkedList<Integer> breadthFirst(Graph graph, int start) {
        SinglyLinkedList<Integer> visited = new SinglyLinkedList<>();
        boolean[] seen = new boolean[graph.getVertexCount()];
        LinkedQueue<Integer> queue = new LinkedQueue<>();
        seen[graph.requireVertex(start)] = true;
        queue.enqueue(start);
        while (!queue.isEmpty()) {
            int vertex = queue.dequeue();
            visited.append(vertex);
            for (Edge edge : graph.neighbors(vertex)) {
                if (!seen[edge.destination()]) {
                    seen[edge.destination()] = true;
                    queue.enqueue(edge.destination());
                }
            }
        }
        return visited;
    }

    /**
     * Depth-first search: follow one branch to its end, then step back.
     *
     * @param graph any graph
     * @param start start vertex
     * @return reachable vertices in the order of the recursive algorithm
     */
    public static SinglyLinkedList<Integer> depthFirst(Graph graph, int start) {
        SinglyLinkedList<Integer> visited = new SinglyLinkedList<>();
        boolean[] seen = new boolean[graph.getVertexCount()];
        LinkedStack<Iterator<Edge>> branches = new LinkedStack<>();
        seen[graph.requireVertex(start)] = true;
        visited.append(start);
        branches.push(graph.neighbors(start).iterator());
        while (!branches.isEmpty()) {
            if (!branches.peek().hasNext()) {
                branches.pop();
                continue;
            }
            int next = branches.peek().next().destination();
            if (!seen[next]) {
                seen[next] = true;
                visited.append(next);
                branches.push(graph.neighbors(next).iterator());
            }
        }
        return visited;
    }

    /**
     * Kahn's algorithm: an order in which every edge points forward.
     *
     * @param graph directed graph without cycles
     * @return all vertices in topological order
     * @throws IllegalArgumentException if the graph is undirected or has a cycle
     */
    public static SinglyLinkedList<Integer> topologicalOrder(Graph graph) {
        if (!graph.isDirected()) {
            throw new IllegalArgumentException("topological order needs a directed graph");
        }
        int[] incoming = new int[graph.getVertexCount()];
        for (Edge edge : graph.edges()) {
            incoming[edge.destination()]++;
        }
        LinkedQueue<Integer> ready = new LinkedQueue<>();
        for (int v = 0; v < incoming.length; v++) {
            if (incoming[v] == 0) {
                ready.enqueue(v);
            }
        }
        SinglyLinkedList<Integer> order = new SinglyLinkedList<>();
        while (!ready.isEmpty()) {
            int vertex = ready.dequeue();
            order.append(vertex);
            for (Edge edge : graph.neighbors(vertex)) {
                if (--incoming[edge.destination()] == 0) {
                    ready.enqueue(edge.destination());
                }
            }
        }
        if (order.getLength() < incoming.length) {
            throw new IllegalArgumentException("the graph has a cycle: " + CycleDetection.findCycle(graph));
        }
        return order;
    }
}
