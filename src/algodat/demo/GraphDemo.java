package algodat.demo;

import algodat.graph.CycleDetection;
import algodat.graph.Dijkstra;
import algodat.graph.Graph;
import algodat.graph.GraphTraversal;
import algodat.graph.MST;

/** Demonstrates graphs on a simplified road map of Lombok. Distances are rounded sample data. */
public final class GraphDemo {
    static final int MATARAM = 0;
    static final int SENGGIGI = 1;
    static final int PRAYA = 2;
    static final int KUTA = 3;
    static final int SELONG = 4;
    static final int SEMBALUN = 5;
    static final int SENARU = 6;

    private GraphDemo() {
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


    /** Builds the sample road map used by the graph demo and the trip planner. */
    static Graph lombok() {
        Graph map = new Graph(7, false, true);
        String[] names = {"Mataram", "Senggigi", "Praya", "Kuta", "Selong", "Sembalun", "Senaru"};
        for (int v = 0; v < names.length; v++) {
            map.setLabel(v, names[v]);
        }
        map.addEdge(MATARAM, SENGGIGI, 12);
        map.addEdge(MATARAM, PRAYA, 28);
        map.addEdge(PRAYA, KUTA, 26);
        map.addEdge(PRAYA, SELONG, 30);
        map.addEdge(MATARAM, SELONG, 50);
        map.addEdge(SELONG, SEMBALUN, 45);
        map.addEdge(SENGGIGI, SENARU, 70);
        map.addEdge(SENARU, SEMBALUN, 42);
        return map;
    }

    static void run() {
        Check.title("GRAPHS - a road map of Lombok (rounded sample distances in km)");
        Graph map = lombok();
        map.printGraph();

        Check.section("Traversal from Mataram");
        Check.that("breadth-first", GraphTraversal.breadthFirst(map, MATARAM),
                "[0 -> 1 -> 2 -> 4 -> 6 -> 3 -> 5]");
        Check.that("depth-first", GraphTraversal.depthFirst(map, MATARAM),
                "[0 -> 1 -> 6 -> 5 -> 4 -> 2 -> 3]");

        Check.section("Minimum spanning tree: cheapest fibre network that connects every town");
        MST.printMST("Kruskal", map, MST.kruskal(map));
        MST.printMST("Prim", map, MST.prim(map));
        Check.that("Kruskal total", MST.totalWeight(MST.kruskal(map)), 183.0);
        Check.that("Prim total", MST.totalWeight(MST.prim(map)), 183.0);

        Check.section("Shortest paths");
        Dijkstra.Result routes = Dijkstra.shortestPaths(map, MATARAM);
        routes.printResults();
        Check.that("Mataram to Sembalun", routes.distanceTo(SEMBALUN), 95.0);
        Check.that("path", routes.pathTo(SEMBALUN), "[0 -> 4 -> 5]");
        Graph island = new Graph(2, true, true);
        island.addEdge(1, 0, 5);
        Check.that("unreachable vertex", Dijkstra.shortestPaths(island, 0).distanceTo(1), "Infinity");
        island.addEdge(0, 1, -2);
        Check.fails("negative weight", IllegalArgumentException.class, () -> Dijkstra.shortestPaths(island, 0));

        Check.section("Cycle detection shows the cycle, not just true or false");
        Check.that("road map", CycleDetection.findCycle(map), "[0 -> 1 -> 6 -> 5 -> 4 -> 2 -> 0]");
        Graph diamond = new Graph(4, true, false);
        diamond.addEdge(0, 1);
        diamond.addEdge(0, 2);
        diamond.addEdge(1, 3);
        diamond.addEdge(2, 3);
        Check.that("directed diamond has no cycle", !CycleDetection.hasCycle(diamond));
        Check.that("topological order", GraphTraversal.topologicalOrder(diamond), "[0 -> 1 -> 2 -> 3]");
        diamond.addEdge(3, 0);
        Check.that("after adding 3 -> 0", CycleDetection.findCycle(diamond), "[0 -> 1 -> 3 -> 0]");
        Graph pair = new Graph(2, false, false);
        pair.addEdge(0, 1);
        Check.that("single undirected edge has no cycle", !CycleDetection.hasCycle(pair));
        pair.addEdge(0, 1);
        Check.that("parallel edges form a cycle", CycleDetection.findCycle(pair), "[0 -> 1 -> 0]");
        Graph loop = new Graph(1, false, false);
        loop.addEdge(0, 0);
        Check.that("self-loop is a cycle", CycleDetection.findCycle(loop), "[0 -> 0]");

        Check.section("Guards");
        Check.fails("weight on unweighted graph", IllegalStateException.class, () -> pair.addEdge(0, 1, 3));
        Check.fails("no weight on weighted graph", IllegalStateException.class, () -> map.addEdge(0, 1));
        Check.fails("unknown vertex", IndexOutOfBoundsException.class, () -> map.addEdge(0, 99, 1));
        Check.fails("spanning tree of a directed graph", IllegalArgumentException.class, () -> MST.prim(island));
    }
}
