package algodat.demo;

import java.util.Objects;

/** Console helper for the demos: prints headings and verifies every claim that a demo makes. */
final class Check {
    private static int passed;
    private static int failed;

    private Check() {
    }

    /** Code that is expected to fail. */
    interface Action {
        void run();
    }

    static void title(String text) {
        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println("  " + text);
        System.out.println("=".repeat(78));
    }

    static void section(String text) {
        System.out.println();
        System.out.println("-- " + text + " " + "-".repeat(Math.max(3, 74 - text.length())));
    }

    /** Compares the printed form of a result with the expected text or value. */
    static void that(String claim, Object actual, Object expected) {
        report(claim + " = " + actual, Objects.equals(String.valueOf(actual), String.valueOf(expected)),
                "expected " + expected);
    }

    static void that(String claim, boolean holds) {
        report(claim, holds, "does not hold");
    }

    static void fails(String claim, Class<? extends RuntimeException> type, Action action) {
        try {
            action.run();
            report(claim, false, "no exception was thrown");
        } catch (RuntimeException e) {
            report(claim + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage(),
                    type.isInstance(e), "expected " + type.getSimpleName());
        }
    }

    /** Prints the totals and returns whether everything passed. */
    static boolean summary() {
        System.out.println();
        System.out.println("CHECKS: " + passed + " passed, " + failed + " failed");
        return failed == 0;
    }

    /** Ends a stand-alone demo with a non-zero exit code if a check failed. */
    static void finish() {
        if (!summary()) {
            System.exit(1);
        }
    }

    private static void report(String line, boolean ok, String problem) {
        System.out.println((ok ? "  [ok]   " : "  [FAIL] ") + line + (ok ? "" : "  <- " + problem));
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }
}
