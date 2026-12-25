package algodat.graph;

import algodat.linkedlist.SinglyLinkedList;
import algodat.stack.LinkedStack;
import java.util.Arrays;
import java.util.Iterator;

/**
 * Cycle detection with an iterative depth-first search. It does not only answer yes or no: it can
 * also show the cycle.
 *
 * <p>Every vertex is NEW, ACTIVE (on the current search path) or DONE. Reaching an ACTIVE vertex
 * closes a cycle. In undirected graphs the edge back to the parent is skipped exactly once, so a
 * second, parallel edge to the parent is correctly reported.
 */
public final class CycleDetection {
    private enum State { NEW, ACTIVE, DONE }

    /** One vertex on the search path together with its unfinished work. */
    private static final class Frame {
        final int vertex;
        final int parent;
        final Iterator<Edge> pending;
        boolean parentEdgeSkipped;

        Frame(Graph graph, int vertex, int parent) {
            this.vertex = vertex;
            this.parent = parent;
            this.pending = graph.neighbors(vertex).iterator();
        }
    }

    private CycleDetection() {
    }

    /**
     * Tests whether a graph contains a cycle.
     *
     * @param graph any graph
     * @return whether a cycle exists
     */
    public static boolean hasCycle(Graph graph) {
        return !findCycle(graph).isEmpty();
    }

    /**
     * Finds one cycle.
     *
     * @param graph any graph
     * @return the vertices of a cycle, with the first repeated at the end, or an empty list
     */
    public static SinglyLinkedList<Integer> findCycle(Graph graph) {
        State[] states = new State[graph.getVertexCount()];
        Arrays.fill(states, State.NEW);
        for (int start = 0; start < states.length; start++) {
            if (states[start] == State.NEW) {
                SinglyLinkedList<Integer> cycle = searchFrom(graph, start, states);
                if (!cycle.isEmpty()) {
                    return cycle;
                }
            }
        }
        return new SinglyLinkedList<>();
    }

    private static SinglyLinkedList<Integer> searchFrom(Graph graph, int start, State[] states) {
        LinkedStack<Frame> path = new LinkedStack<>();
        path.push(new Frame(graph, start, -1));
        states[start] = State.ACTIVE;
        while (!path.isEmpty()) {
            Frame frame = path.peek();
            if (!frame.pending.hasNext()) {
                states[frame.vertex] = State.DONE;
                path.pop();
                continue;
            }
            int next = frame.pending.next().destination();
            if (!graph.isDirected() && next == frame.parent && !frame.parentEdgeSkipped) {
                frame.parentEdgeSkipped = true;
            } else if (states[next] == State.ACTIVE) {
                return unwind(path, next);
            } else if (states[next] == State.NEW) {
                states[next] = State.ACTIVE;
                path.push(new Frame(graph, next, frame.vertex));
            }
        }
        return new SinglyLinkedList<>();
    }

    /** Pops the search path back to the vertex that closes the cycle. */
    private static SinglyLinkedList<Integer> unwind(LinkedStack<Frame> path, int closing) {
        SinglyLinkedList<Integer> cycle = SinglyLinkedList.of(closing);
        int vertex;
        do {
            vertex = path.pop().vertex;
            cycle.prepend(vertex);
        } while (vertex != closing);
        return cycle;
    }
}
