[Home](../README.md) | [Linked List](LINKED_LIST.md) | [Sorting](SORTING.md) | [Stack](STACK.md) | [Queue](QUEUE.md) | [Tree](TREE.md) | **[ Graph ]** | [Technical Report](TECHNICAL_REPORT.md)

---

# Graph

`algodat.graph`

A graph class for all four combinations of directed or undirected and weighted or unweighted, with six algorithms that run on the library's own list, stack, queue and sort.

![The sample road map (rounded distances in km) and its minimum spanning tree](assets/lombok-mst.png)

## Overview

| Class | Role |
|---|---|
| `Edge` | Immutable record, ordered by weight |
| `Graph` | Adjacency lists plus a list with every edge once; optional vertex labels |
| `GraphTraversal` | Breadth-first, depth-first and topological order |
| `CycleDetection` | Finds a cycle and returns it |
| `MST` | Kruskal and Prim |
| `Dijkstra` | Shortest distances and paths |

## API Reference

### Graph and Edge

| Signature | Description |
|---|---|
| `Graph(int vertices, boolean directed, boolean weighted)` | Creates a graph without edges |
| `void addEdge(int source, int destination)` | Unweighted graphs only |
| `void addEdge(int source, int destination, double weight)` | Weighted graphs only |
| `Iterable<Edge> neighbors(int vertex)` | Outgoing edges, read-only |
| `Iterable<Edge> edges()` | Every edge once, read-only |
| `int degree(int vertex)` | Number of outgoing edges |
| `int getVertexCount()` | Number of vertices |
| `int getEdgeCount()` | Number of edges |
| `boolean isDirected()` | Whether edges have a direction |
| `boolean isWeighted()` | Whether edges have weights |
| `void setLabel(int vertex, String label)` | Names a vertex |
| `String getLabel(int vertex)` | Name, or the number if unnamed |
| `void printGraph()` | Prints the adjacency lists |
| `record Edge(int source, int destination, double weight)` | Has `source()`, `destination()`, `weight()`, `reversed()` and `compareTo` |

### Algorithms (static methods)

| Signature | Description |
|---|---|
| `SinglyLinkedList<Integer> GraphTraversal.breadthFirst(Graph graph, int start)` | Nearest vertices first |
| `SinglyLinkedList<Integer> GraphTraversal.depthFirst(Graph graph, int start)` | One branch at a time |
| `SinglyLinkedList<Integer> GraphTraversal.topologicalOrder(Graph graph)` | Kahn's algorithm; rejects cycles |
| `boolean CycleDetection.hasCycle(Graph graph)` | Whether any cycle exists |
| `SinglyLinkedList<Integer> CycleDetection.findCycle(Graph graph)` | One cycle, first vertex repeated at the end, or an empty list |
| `SinglyLinkedList<Edge> MST.kruskal(Graph graph)` | Minimum spanning tree or forest |
| `SinglyLinkedList<Edge> MST.prim(Graph graph)` | Same weight, grown from a vertex |
| `double MST.totalWeight(Iterable<Edge> edges)` | Sum of weights |
| `void MST.printMST(String title, Graph graph, Iterable<Edge> edges)` | Prints edges and total |
| `Dijkstra.Result Dijkstra.shortestPaths(Graph graph, int source)` | Rejects negative weights |

### Dijkstra.Result

| Signature | Description |
|---|---|
| `double distanceTo(int vertex)` | Infinity if unreachable |
| `SinglyLinkedList<Integer> pathTo(int vertex)` | Vertices from source to target; empty if unreachable |
| `boolean isReachable(int vertex)` | Whether a path exists |
| `void printResults()` | Prints every distance and path |

## Time and Space Complexity

| Operation | Time | Extra space |
|---|---|---|
| addEdge | O(1) | O(1); the graph is O(V + E) |
| breadthFirst, depthFirst | O(V + E) | O(V) |
| topologicalOrder | O(V + E) | O(V) |
| hasCycle, findCycle | O(V + E) | O(V) |
| kruskal | O(E log E + V) | O(V + E) |
| prim | O(E log E + V) | O(V + E) |
| shortestPaths | O(V + E log E) | O(V + E) |

**Guards.** The wrong `addEdge` overload throws `IllegalStateException`, an unknown vertex `IndexOutOfBoundsException`, and an algorithm that does not fit the graph `IllegalArgumentException`.

## Usage Example

```java
import algodat.graph.CycleDetection;
import algodat.graph.Dijkstra;
import algodat.graph.Graph;
import algodat.graph.MST;

Graph roads = new Graph(4, false, true);
roads.addEdge(0, 1, 7);
roads.addEdge(0, 2, 2);
roads.addEdge(2, 1, 3);
roads.addEdge(1, 3, 4);

Dijkstra.Result routes = Dijkstra.shortestPaths(roads, 0);
double distance = routes.distanceTo(3);                    // 9.0
System.out.println(routes.pathTo(3));                      // [0 -> 2 -> 1 -> 3]
System.out.println(MST.totalWeight(MST.kruskal(roads)));   // 9.0
System.out.println(CycleDetection.findCycle(roads));       // [0 -> 1 -> 2 -> 0]
```

## Run the Demo

```
java -cp out algodat.demo.GraphDemo
```

Compile first; see [Quick Start](../README.md#quick-start).

---

[Prev: Tree](TREE.md) | [Home](../README.md) | [Next: Technical Report](TECHNICAL_REPORT.md)
