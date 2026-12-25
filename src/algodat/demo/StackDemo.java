package algodat.demo;

import algodat.stack.InfixToPostfix;
import algodat.stack.LinkedStack;
import algodat.stack.Stack;
import java.util.NoSuchElementException;

/** Demonstrates the stack and the expression engine. */
public final class StackDemo {

    private StackDemo() {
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
        Check.title("STACK - LIFO and the shunting-yard algorithm");
        Check.section("Basic operations");
        Stack<String> history = new LinkedStack<>();
        Check.fails("pop() on empty stack", NoSuchElementException.class, history::pop);
        history.push("open file");
        history.push("type text");
        history.push("make bold");
        history.printStack();
        Check.that("undo", history.pop(), "make bold");
        Check.that("peek", history.peek(), "type text");
        Check.that("size", history.size(), 2);

        Check.section("Watching the algorithm convert (a + b) * c ^ 2");
        System.out.print(InfixToPostfix.trace("(a + b) * c ^ 2"));
        Check.that("postfix", InfixToPostfix.toPostfix("(a + b) * c ^ 2"), "a b + c 2 ^ *");

        Check.section("Evaluation");
        evaluate("8 + 2 * 5", 18);
        evaluate("(8 + 2) * 5", 50);
        evaluate("2 ^ 3 ^ 2", 512);
        evaluate("-2 ^ 2", -4);
        evaluate("2 ^ -1", 0.5);
        evaluate("3 - -4", 7);
        evaluate("17 % 5 / .5", 4);
        evaluate("-(1.5 + 2.5) * 3", -12);

        Check.section("Malformed input is rejected with its position");
        for (String broken : new String[] {"(1 + 2", "1 + 2)", "3 4", "5 * / 2", "()", "7 +", "2 $ 3", "1.2.3"}) {
            Check.fails("'" + broken + "'", IllegalArgumentException.class, () -> InfixToPostfix.toPostfix(broken));
        }
        Check.fails("'1 / 0'", ArithmeticException.class, () -> InfixToPostfix.evaluate("1 / 0"));
    }

    private static void evaluate(String infix, double expected) {
        Check.that(infix, InfixToPostfix.evaluate(infix), expected);
    }
}
