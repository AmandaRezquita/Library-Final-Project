package algodat.demo;

import algodat.linkedlist.CircularDoublyLinkedList;
import algodat.linkedlist.CircularSinglyLinkedList;
import algodat.linkedlist.DoublyLinkedList;
import algodat.linkedlist.LinkedList;
import algodat.linkedlist.SinglyLinkedList;
import algodat.oop.Beach;
import algodat.oop.Mountain;
import algodat.oop.Place;
import java.util.NoSuchElementException;

/** Demonstrates the four linked lists, including one CRUD script that runs unchanged on each. */
public final class LinkedListDemo {

    private LinkedListDemo() {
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
        Check.title("LINKED LISTS - one contract, four shapes");
        crud("SinglyLinkedList", new SinglyLinkedList<>(), "[Z -> B -> D -> E]", "[E -> D -> B -> Z]");
        crud("CircularSinglyLinkedList", new CircularSinglyLinkedList<>(),
                "( Z -> B -> D -> E -> ^Z )", "( E -> D -> B -> Z -> ^E )");
        crud("DoublyLinkedList", new DoublyLinkedList<>(),
                "[Z <-> B <-> D <-> E]", "[E <-> D <-> B <-> Z]");
        crud("CircularDoublyLinkedList", new CircularDoublyLinkedList<>(),
                "( Z <-> B <-> D <-> E <-> ^Z )", "( E <-> D <-> B <-> Z <-> ^E )");

        Check.section("Walking backwards");
        DoublyLinkedList<Integer> numbers = DoublyLinkedList.of(10, 20, 30);
        numbers.printList();
        numbers.printReverse();
        Check.that("reverse walk", numbers.toReverseString(), "[30 <-> 20 <-> 10]");
        Check.that("reverse walk of a ring", CircularDoublyLinkedList.of(10, 20, 30).toReverseString(),
                "( 30 <-> 20 <-> 10 <-> ^30 )");

        Check.section("Josephus problem on a ring: 7 people, every 3rd leaves");
        CircularSinglyLinkedList<Integer> circle = CircularSinglyLinkedList.of(1, 2, 3, 4, 5, 6, 7);
        SinglyLinkedList<Integer> leaving = new SinglyLinkedList<>();
        while (circle.getLength() > 1) {
            circle.rotate();
            circle.rotate();
            leaving.append(circle.removeFirst());
        }
        Check.that("leaving order", leaving, "[3 -> 6 -> 2 -> 7 -> 5 -> 1]");
        Check.that("survivor", circle.get(0), 4);

        Check.section("Polymorphic payload from algodat.oop");
        SinglyLinkedList<Place> places = new SinglyLinkedList<>();
        places.append(new Beach("Tanjung Aan", 120, false));
        places.append(new Mountain("Rinjani", 2880, 3726));
        for (Place place : places) {
            System.out.println("  " + place.describe());
        }
        Check.that("found by value", places.indexOf(new Mountain("Rinjani", 1, 1)), 1);
    }

    private static void crud(String name, LinkedList<String> list, String expected, String reversed) {
        Check.section(name);
        Check.fails("removeFirst() on empty list", NoSuchElementException.class, list::removeFirst);
        list.append("B");
        list.append("C");
        list.append("E");
        list.prepend("A");
        list.insert(3, "D");
        list.printList();
        Check.that("set(0, Z) returns the old value", list.set(0, "Z"), "A");
        Check.that("remove(2)", list.remove(2), "C");
        Check.that("content", list, expected);
        Check.that("get(3)", list.get(3), "E");
        Check.that("indexOf(D)", list.indexOf("D"), 2);
        Check.fails("get(4)", IndexOutOfBoundsException.class, () -> list.get(4));
        list.reverse();
        Check.that("reversed", list, reversed);
        Check.that("all links are intact", list.verifyInvariant());
        Check.that("removeLast()", list.removeLast(), "Z");
        while (!list.isEmpty()) {
            list.removeFirst();
        }
        Check.that("links are intact after emptying the list", list.verifyInvariant());
    }
}
