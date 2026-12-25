import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * Tests the tests: plants one bug at a time in a copy of the library and expects the test suite to
 * fail. The real sources are never touched.
 *
 * <pre>java scripts/MutationCheck.java</pre>
 */
public final class MutationCheck {
    private record Mutant(String bug, String file, String original, String replacement) {
    }

    private static final Path COPY = Path.of("build", "mutant");
    private static final List<Mutant> MUTANTS = List.of(
        new Mutant("ring not closed", "linkedlist/CircularSinglyLinkedList.java",
                "tail.setNext(head);",
                "tail.setNext(null);"),
        new Mutant("stale head.prev", "linkedlist/DoublyLinkedList.java",
                "getHead().setPrev(null);",
                ""),
        new Mutant("length not updated", "linkedlist/LinkedList.java",
                "link(before, removed.getNext());\n        length--;",
                "link(before, removed.getNext());"),
        new Mutant("unstable merge", "sorting/MergeSort.java",
                "right.getData()) <= 0",
                "right.getData()) < 0"),
        new Mutant("unstable insertion", "sorting/InsertionSort.java",
                "node.getData()) <= 0) {\n                    before",
                "node.getData()) < 0) {\n                    before"),
        new Mutant("first-element pivot", "sorting/QuickSort.java",
                "T pivot = medianOfThree(chain, order);",
                "T pivot = chain.getData();"),
        new Mutant("left-associative power", "stack/InfixToPostfix.java",
                "&& !incoming.equals(\"^\")",
                ""),
        new Mutant("wrong wrap-around", "queue/CircularArrayQueue.java",
                "front = slot(1);",
                "front = front + 1 == slots.length ? 1 % slots.length : front + 1;"),
        new Mutant("FIFO ties lost", "queue/PriorityNode.java",
                "Long.compare(arrival, other.arrival)",
                "0"),
        new Mutant("successor not copied", "tree/BinarySearchTree.java",
                "node.setData(successor.getData());",
                ""),
        new Mutant("wrong double rotation", "tree/AVLTree.java",
                "balanceOf(node.getLeft()) < 0",
                "balanceOf(node.getLeft()) > 0"),
        new Mutant("heap root not sifted", "tree/HeapTree.java",
                "i = size / 2 - 1; i >= 0",
                "i = size / 2 - 1; i > 0"),
        new Mutant("parallel edges ignored", "graph/CycleDetection.java",
                "frame.parentEdgeSkipped = true;",
                ""),
        new Mutant("Prim keeps cycles", "graph/MST.java",
                "if (!inTree[edge.destination()]) {\n                    chosen",
                "if (true) {\n                    chosen"),
        new Mutant("no relaxation", "graph/Dijkstra.java",
                "if (candidate < distance[edge.destination()])",
                "if (distance[edge.destination()] == Double.POSITIVE_INFINITY)"),
        new Mutant("vertex released early", "graph/GraphTraversal.java",
                "--incoming[edge.destination()] == 0",
                "--incoming[edge.destination()] <= 1")
    );

    public static void main(String[] args) throws Exception {
        int caught = 0;
        for (Mutant mutant : MUTANTS) {
            copyTree(Path.of("src"), COPY.resolve("src"));
            copyTree(Path.of("test"), COPY.resolve("test"));
            Path file = COPY.resolve(Path.of("src", "algodat")).resolve(mutant.file());
            String source = Files.readString(file).replace("\r\n", "\n");
            if (source.split(java.util.regex.Pattern.quote(mutant.original()), -1).length != 2) {
                throw new IllegalStateException("outdated mutant: " + mutant.bug());
            }
            Files.writeString(file, source.replace(mutant.original(), mutant.replacement()));
            boolean detected = !testsPass();
            caught += detected ? 1 : 0;
            System.out.printf("%-10s %-32s %s%n", detected ? "CAUGHT" : "SURVIVED", mutant.file(), mutant.bug());
        }
        System.out.println(caught + " of " + MUTANTS.size() + " planted bugs caught");
        if (caught < MUTANTS.size()) {
            System.exit(1);
        }
    }

    private static boolean testsPass() throws IOException, InterruptedException {
        List<String> compile = new ArrayList<>(List.of("javac", "-nowarn", "-d", COPY.resolve("out").toString()));
        try (Stream<Path> files = Files.walk(COPY)) {
            files.map(Path::toString).filter(name -> name.endsWith(".java")).forEach(compile::add);
        }
        if (run(compile) != 0) {
            throw new IllegalStateException("mutant does not compile");
        }
        return run(List.of("java", "-Xmx300m", "-cp", COPY.resolve("out").toString(), "algodat.test.TestSuite")) == 0;
    }

    /** Runs a JDK tool silently. A mutant that hangs for 30 seconds counts as caught. */
    private static int run(List<String> command) throws IOException, InterruptedException {
        List<String> full = new ArrayList<>(command);
        full.set(0, Path.of(System.getProperty("java.home"), "bin", command.get(0)).toString());
        File log = Files.createTempFile("mutant", ".log").toFile();
        Process process = new ProcessBuilder(full).redirectErrorStream(true).redirectOutput(log).start();
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly().waitFor();
            return -1;
        }
        return process.exitValue();
    }

    private static void copyTree(Path from, Path to) throws IOException {
        try (Stream<Path> files = Files.walk(from)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                Path target = to.resolve(from.relativize(file));
                Files.createDirectories(target.getParent());
                Files.write(target, Files.readAllBytes(file));
            }
        }
    }
}
