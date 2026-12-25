package algodat.demo;

import algodat.graph.Dijkstra;
import algodat.graph.Graph;
import algodat.graph.GraphTraversal;
import algodat.linkedlist.DoublyLinkedList;
import algodat.linkedlist.SinglyLinkedList;
import algodat.oop.Beach;
import algodat.oop.Mountain;
import algodat.oop.Place;
import algodat.queue.PriorityQueue;
import algodat.sorting.MergeSort;
import algodat.stack.InfixToPostfix;
import algodat.stack.LinkedStack;
import algodat.tree.AVLTree;
import java.util.Comparator;

/** Capstone: one small application, a Lombok trip planner, that needs all seven library packages. */
public final class TripPlannerDemo {

    private TripPlannerDemo() {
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
        Check.title("CAPSTONE - Lombok trip planner built from all seven packages");

        Check.section("1. oop + linkedlist + sorting: catalogue, shortest visit first");
        SinglyLinkedList<Place> catalogue = SinglyLinkedList.of(
                new Mountain("Pergasingan Hill", 240, 1700),
                new Beach("Tanjung Aan", 120, false),
                new Beach("Senggigi", 90, true),
                new Beach("Selong Belanak", 150, true));
        MergeSort.sort(catalogue, Comparator.comparingInt(Place::getVisitMinutes));
        for (Place place : catalogue) {
            System.out.println("  " + place.describe());
        }
        Check.that("shortest visit", catalogue.get(0), "Senggigi");

        Check.section("2. tree: alphabetical index with range search");
        AVLTree<String> index = new AVLTree<>();
        for (Place place : catalogue) {
            index.insert(place.getName());
        }
        Check.that("names from S to T", index.range("S", "T"), "[Selong Belanak -> Senggigi]");

        Check.section("3. queue: greedy choice within a budget of 400 minutes");
        PriorityQueue<Place> wishes = new PriorityQueue<>();
        for (Place place : catalogue) {
            wishes.enqueue(place, place instanceof Mountain ? 1 : 2); // mountains first
        }
        SinglyLinkedList<Place> chosen = new SinglyLinkedList<>();
        int minutesLeft = 400;
        while (!wishes.isEmpty()) {
            Place next = wishes.dequeue();
            if (next.getVisitMinutes() <= minutesLeft) {
                chosen.append(next);
                minutesLeft -= next.getVisitMinutes();
            }
        }
        Check.that("chosen", chosen, "[Pergasingan Hill -> Senggigi]");
        Check.that("minutes left", minutesLeft, 70);

        Check.section("4. graph: shortest road to Sembalun, and the way back");
        Graph map = GraphDemo.lombok();
        Dijkstra.Result routes = Dijkstra.shortestPaths(map, GraphDemo.MATARAM);
        DoublyLinkedList<String> route = new DoublyLinkedList<>();
        for (int town : routes.pathTo(GraphDemo.SEMBALUN)) {
            route.append(map.getLabel(town));
        }
        Check.that("outbound", route, "[Mataram <-> Selong <-> Sembalun]");
        Check.that("return", route.toReverseString(), "[Sembalun <-> Selong <-> Mataram]");

        Check.section("5. graph: preparation steps in a valid order");
        String[] steps = {"start driving", "pack bags", "book homestay", "choose date"};
        Graph plan = new Graph(steps.length, true, false);
        plan.addEdge(3, 2);
        plan.addEdge(2, 1);
        plan.addEdge(1, 0);
        SinglyLinkedList<String> order = new SinglyLinkedList<>();
        for (int step : GraphTraversal.topologicalOrder(plan)) {
            order.append(steps[step]);
        }
        Check.that("order", order, "[choose date -> book homestay -> pack bags -> start driving]");

        Check.section("6. stack: fuel cost formula and undo");
        double kilometers = 2 * routes.distanceTo(GraphDemo.SEMBALUN);
        String formula = "(" + kilometers + " / 38) * 10000"; // 38 km per litre, Rp10,000 per litre
        Check.that("fuel cost in rupiah for " + formula, InfixToPostfix.evaluate(formula), 50000.0);
        LinkedStack<Place> undo = new LinkedStack<>();
        for (Place place : chosen) {
            undo.push(place);
        }
        Check.that("undo removes the last choice", undo.pop(), "Senggigi");
    }
}
