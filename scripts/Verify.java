import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.spi.ToolProvider;
import java.util.stream.Stream;

/**
 * One-command build and quality gate. Works the same on Windows, macOS and Linux and needs only a JDK:
 *
 * <pre>java scripts/Verify.java</pre>
 */
public final class Verify {
    private static final Path OUT = Path.of("out");
    private static final Path TEST_OUT = Path.of("build", "test");

    public static void main(String[] args) throws Exception {
        if (!Files.isDirectory(Path.of("src", "algodat"))) {
            throw new IllegalStateException("run this from the repository root");
        }
        step("1. Compile the library (all lint checks on, warnings are errors)");
        delete(OUT);
        delete(TEST_OUT);
        List<String> options = List.of("--release", "17", "-encoding", "UTF-8", "-Xlint:all", "-Werror");
        compile(options, List.of("-Xdoclint:all/public", "-d", OUT.toString()), Path.of("src"));

        step("2. Compile and run the test suite");
        compile(options, List.of("-cp", OUT.toString(), "-d", TEST_OUT.toString()), Path.of("test"));
        java("-cp", OUT + java.io.File.pathSeparator + TEST_OUT, "algodat.test.TestSuite");

        step("3. Package out/algodat.jar and run every demo from the JAR");
        Path jar = OUT.resolve("algodat.jar");
        Path outside = Path.of("build", "algodat.jar"); // built elsewhere first, so it never contains itself
        tool("jar", List.of("cfe", outside.toString(), "algodat.demo.AllDemos", "-C", OUT.toString(), "."));
        Files.move(outside, jar);
        java("-jar", jar.toString());

        step("4. Check documentation links and stray files");
        checkLinks();
        checkStrayClasses();
        checkImports();
        System.out.println("\nBUILD VERIFIED");
    }

    private static void compile(List<String> options, List<String> more, Path root) throws IOException {
        List<String> arguments = new ArrayList<>(options);
        arguments.addAll(more);
        List<Path> sources = find(root, ".java");
        sources.forEach(source -> arguments.add(source.toString()));
        tool("javac", arguments);
        System.out.println(sources.size() + " files under " + root + " compiled with 0 errors and 0 warnings");
    }

    private static void tool(String name, List<String> arguments) {
        ToolProvider tool = ToolProvider.findFirst(name)
                .orElseThrow(() -> new IllegalStateException(name + " not found: a full JDK is required"));
        PrintWriter console = new PrintWriter(System.out, true);
        if (tool.run(console, console, arguments.toArray(new String[0])) != 0) {
            throw new IllegalStateException(name + " failed");
        }
    }

    private static void java(String... arguments) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(List.of(arguments));
        if (new ProcessBuilder(command).inheritIO().start().waitFor() != 0) {
            throw new IllegalStateException("failed: " + String.join(" ", arguments));
        }
    }

    /** Every relative link must point to an existing file and, with a fragment, to an existing heading. */
    private static void checkLinks() throws IOException {
        List<Path> pages = new ArrayList<>(find(Path.of("docs"), ".md"));
        pages.add(Path.of("README.md"));
        Pattern link = Pattern.compile("\\]\\(([^)\\s]+)\\)|(?:href|src)=\"([^\"]+)\"");
        int checked = 0;
        List<String> broken = new ArrayList<>();
        for (Path page : pages) {
            Matcher matcher = link.matcher(withoutCode(Files.readString(page)));
            while (matcher.find()) {
                String target = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
                if (target.matches("[a-z]+:.*")) {
                    continue;
                }
                checked++;
                String[] parts = target.split("#", 2);
                Path file = parts[0].isEmpty() ? page : page.resolveSibling(parts[0]).normalize();
                if (!Files.exists(file) || (parts.length == 2 && !anchors(file).contains(parts[1]))) {
                    broken.add(page + " -> " + target);
                }
            }
        }
        System.out.println(pages.size() + " pages, " + checked + " relative links, " + broken.size() + " broken");
        failIfAny("broken links", broken);
    }

    private static Set<String> anchors(Path page) throws IOException {
        Set<String> anchors = new HashSet<>();
        for (String line : withoutCode(Files.readString(page)).split("\\R")) {
            if (line.matches("#{1,6} .*")) {
                anchors.add(line.replaceFirst("#+ ", "").toLowerCase()
                        .replaceAll("[^\\p{L}\\p{N} _-]", "").replace(' ', '-'));
            }
        }
        return anchors;
    }

    private static String withoutCode(String markdown) {
        return markdown.replaceAll("(?s)```.*?```", "");
    }

    private static void checkStrayClasses() throws IOException {
        List<String> stray = new ArrayList<>();
        for (Path file : find(Path.of("."), ".class")) {
            Path path = file.normalize();
            if (!path.startsWith(OUT) && !path.startsWith("build")) {
                stray.add(path.toString());
            }
        }
        System.out.println(stray.size() + " stray .class files");
        failIfAny("stray class files", stray);
    }

    /** The library must not lean on java.util collections; that is its whole point. */
    private static void checkImports() throws IOException {
        Pattern forbidden = Pattern.compile("java\\.util\\.(\\w*(List|Map|Set|Deque|Queue|Stack|Vector)|Collections)\\b");
        List<String> found = new ArrayList<>();
        for (Path source : find(Path.of("src"), ".java")) {
            if (forbidden.matcher(Files.readString(source)).find()) {
                found.add(source.toString());
            }
        }
        System.out.println(found.size() + " library files use a java.util collection");
        failIfAny("java.util collections", found);
    }

    private static void failIfAny(String what, List<String> problems) {
        if (!problems.isEmpty()) {
            throw new IllegalStateException(what + ": " + problems);
        }
    }

    private static List<Path> find(Path root, String suffix) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(file -> file.toString().endsWith(suffix)).sorted().toList();
        }
    }

    private static void delete(Path directory) throws IOException {
        if (Files.exists(directory)) {
            try (Stream<Path> files = Files.walk(directory)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(file);
                }
            }
        }
    }

    private static void step(String title) {
        System.out.println("\n### " + title);
    }
}
