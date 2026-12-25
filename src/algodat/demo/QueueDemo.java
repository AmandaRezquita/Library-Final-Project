package algodat.demo;

import algodat.queue.CircularArrayQueue;
import algodat.queue.DoublyLinkedQueue;
import algodat.queue.LinkedQueue;
import algodat.queue.PriorityQueue;
import algodat.queue.Queue;
import java.util.NoSuchElementException;

/** Demonstrates the four queues and a palindrome checker. */
public final class QueueDemo {

    private QueueDemo() {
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
        Check.title("QUEUE - four ways to wait in line");
        fifo("LinkedQueue", new LinkedQueue<>());
        fifo("DoublyLinkedQueue", new DoublyLinkedQueue<>());
        fifo("CircularArrayQueue", new CircularArrayQueue<>(3));

        Check.section("Ring buffer: indexes wrap, slots are reused (* marks the front)");
        CircularArrayQueue<String> buffer = new CircularArrayQueue<>(4);
        for (String item : new String[] {"A", "B", "C", "D"}) {
            buffer.enqueue(item);
        }
        System.out.println("  full        " + buffer.toSlotString());
        Check.fails("enqueue(E) into a full buffer", IllegalStateException.class, () -> buffer.enqueue("E"));
        buffer.dequeue();
        buffer.dequeue();
        buffer.enqueue("E");
        System.out.println("  wrapped     " + buffer.toSlotString());
        Check.that("physical slots", buffer.toSlotString(), "| E | _ |*C | D |");
        Check.that("logical order", buffer, "front [C, D, E] rear");

        Check.section("Priority queue: hospital triage (1 = most urgent)");
        PriorityQueue<String> triage = new PriorityQueue<>();
        triage.enqueue("sprained ankle", 4);
        triage.enqueue("chest pain", 1);
        triage.enqueue("fever", 3);
        triage.enqueue("severe bleeding", 1);
        triage.printQueue();
        Check.that("1st", triage.dequeue(), "chest pain");
        Check.that("2nd, same priority but arrived later", triage.dequeue(), "severe bleeding");
        Check.that("3rd", triage.dequeue(), "fever");
        Check.that("4th", triage.dequeue(), "sprained ankle");

        Check.section("Palindrome checker with a double-ended queue");
        Check.that("'Kasur ini rusak' is a palindrome", isPalindrome("Kasur ini rusak"));
        Check.that("'Was it a car or a cat I saw?' is a palindrome", isPalindrome("Was it a car or a cat I saw?"));
        Check.that("'Algodat' is not a palindrome", !isPalindrome("Algodat"));
    }

    /** Compares letters and digits from both ends towards the middle, ignoring case. */
    static boolean isPalindrome(String text) {
        DoublyLinkedQueue<Character> letters = new DoublyLinkedQueue<>();
        for (char c : text.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                letters.enqueue(Character.toLowerCase(c));
            }
        }
        while (letters.size() > 1) {
            if (!letters.dequeue().equals(letters.dequeueRear())) {
                return false;
            }
        }
        return true;
    }

    private static void fifo(String name, Queue<Integer> queue) {
        Check.section(name);
        Check.fails("dequeue() on empty queue", NoSuchElementException.class, queue::dequeue);
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        queue.printQueue();
        Check.that("first in, first out", queue.dequeue() + ", " + queue.dequeue() + ", " + queue.dequeue(), "1, 2, 3");
        Check.that("empty again", queue.isEmpty());
    }
}
