package algodat.stack;

import algodat.linkedlist.SinglyLinkedList;

/**
 * Expression engine based on Dijkstra's shunting-yard algorithm.
 *
 * <p>Supported: decimal numbers, variable names, {@code + - * / % ^}, parentheses and unary minus.
 * {@code ^} is right-associative. Unary minus is written as {@code ~} in postfix output and binds
 * tighter than {@code *} but looser than {@code ^}, so {@code -2 ^ 2} is {@code -4}.
 */
public final class InfixToPostfix {
    private static final String NEGATE = "~";
    private static final String BINARY = "+-*/%^";

    private InfixToPostfix() {
    }

    /**
     * Splits an expression into tokens. Spaces are optional.
     *
     * @param infix infix expression
     * @return tokens in order; unary minus becomes {@code ~}
     * @throws IllegalArgumentException if the expression is malformed; the message names the position
     */
    public static SinglyLinkedList<String> tokenize(String infix) {
        if (infix == null || infix.isBlank()) {
            throw new IllegalArgumentException("the expression is empty");
        }
        SinglyLinkedList<String> tokens = new SinglyLinkedList<>();
        LinkedStack<Integer> open = new LinkedStack<>();
        boolean operandExpected = true;
        int i = 0;
        while (i < infix.length()) {
            char c = infix.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (Character.isLetterOrDigit(c) || c == '.') {
                require(operandExpected, "operator expected", i);
                int start = i;
                while (i < infix.length() && isOperandPart(infix.charAt(i))) {
                    i++;
                }
                tokens.append(checkOperand(infix.substring(start, i), start));
                operandExpected = false;
                continue;
            }
            if (c == '(') {
                require(operandExpected, "operator expected", i);
                open.push(i);
                tokens.append("(");
            } else if (c == ')') {
                require(!operandExpected, "operand expected", i);
                require(!open.isEmpty(), "unmatched ')'", i);
                open.pop();
                tokens.append(")");
            } else if (c == '-' && operandExpected) {
                tokens.append(NEGATE);
            } else if (BINARY.indexOf(c) >= 0) {
                require(!operandExpected, "operand expected", i);
                tokens.append(String.valueOf(c));
                operandExpected = true;
            } else {
                throw new IllegalArgumentException("unknown character '" + c + "' at position " + i);
            }
            i++;
        }
        require(!operandExpected, "operand expected", infix.length());
        if (!open.isEmpty()) {
            require(false, "unclosed '('", open.peek());
        }
        return tokens;
    }

    /**
     * Converts infix to postfix.
     *
     * @param infix infix expression
     * @return space-separated postfix expression
     */
    public static String toPostfix(String infix) {
        return convert(infix, null);
    }

    /**
     * Shows how the algorithm works: one row per token with the operator stack and the output.
     *
     * @param infix infix expression
     * @return a printable table
     */
    public static String trace(String infix) {
        StringBuilder table = new StringBuilder(row("TOKEN", "STACK (top first)", "OUTPUT"));
        convert(infix, table);
        return table.toString();
    }

    /**
     * Evaluates a postfix expression that contains only numbers and operators.
     *
     * @param postfix space-separated postfix expression
     * @return the result
     * @throws ArithmeticException on division by zero
     * @throws IllegalArgumentException if the expression is malformed or contains variables
     */
    public static double evaluatePostfix(String postfix) {
        LinkedStack<Double> values = new LinkedStack<>();
        for (String token : postfix.trim().split("\\s+")) {
            if (token.equals(NEGATE)) {
                requireOperands(values, 1, token);
                values.push(-values.pop());
            } else if (isBinaryOperator(token)) {
                requireOperands(values, 2, token);
                double right = values.pop();
                double left = values.pop();
                values.push(apply(token.charAt(0), left, right));
            } else {
                values.push(parse(token));
            }
        }
        if (values.size() != 1) {
            throw new IllegalArgumentException("malformed postfix expression: " + postfix);
        }
        return values.pop();
    }

    /**
     * Converts and evaluates in one step.
     *
     * @param infix infix expression with numbers only
     * @return the result
     */
    public static double evaluate(String infix) {
        return evaluatePostfix(toPostfix(infix));
    }

    /**
     * Binding strength of an operator.
     *
     * @param operator operator symbol, {@code ~} for unary minus
     * @return 1 (additive), 2 (multiplicative), 3 (negation) or 4 (power)
     */
    public static int precedence(String operator) {
        return switch (operator) {
            case "+", "-" -> 1;
            case "*", "/", "%" -> 2;
            case NEGATE -> 3;
            case "^" -> 4;
            default -> throw new IllegalArgumentException("not an operator: " + operator);
        };
    }

    // ---- internals ---------------------------------------------------------------------------

    private static String convert(String infix, StringBuilder table) {
        SinglyLinkedList<String> output = new SinglyLinkedList<>();
        LinkedStack<String> operators = new LinkedStack<>();
        for (String token : tokenize(infix)) {
            if (token.equals("(")) {
                operators.push(token);
            } else if (token.equals(")")) {
                while (!operators.peek().equals("(")) {
                    output.append(operators.pop());
                }
                operators.pop();
            } else if (token.equals(NEGATE)) {
                operators.push(token); // a prefix operator never closes what stands before it
            } else if (isBinaryOperator(token)) {
                while (!operators.isEmpty() && leavesBefore(operators.peek(), token)) {
                    output.append(operators.pop());
                }
                operators.push(token);
            } else {
                output.append(token);
            }
            record(table, token, operators, output);
        }
        while (!operators.isEmpty()) {
            output.append(operators.pop());
        }
        record(table, "(end)", operators, output);
        return spaced(output);
    }

    private static boolean leavesBefore(String top, String incoming) {
        if (top.equals("(")) {
            return false;
        }
        int difference = precedence(top) - precedence(incoming);
        return difference > 0 || (difference == 0 && !incoming.equals("^"));
    }

    private static double apply(char operator, double left, double right) {
        if ((operator == '/' || operator == '%') && right == 0) {
            throw new ArithmeticException("division by zero");
        }
        return switch (operator) {
            case '+' -> left + right;
            case '-' -> left - right;
            case '*' -> left * right;
            case '/' -> left / right;
            case '%' -> left % right;
            default -> Math.pow(left, right);
        };
    }

    private static boolean isBinaryOperator(String token) {
        return token.length() == 1 && BINARY.contains(token);
    }

    private static boolean isOperandPart(char c) {
        return Character.isLetterOrDigit(c) || c == '.' || c == '_';
    }

    private static String checkOperand(String operand, int position) {
        if (!Character.isLetter(operand.charAt(0)) && !operand.matches("\\d+(\\.\\d+)?|\\.\\d+")) {
            throw new IllegalArgumentException("invalid number '" + operand + "' at position " + position);
        }
        return operand;
    }

    private static double parse(String token) {
        try {
            return Double.parseDouble(token);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("not a number: " + token, e);
        }
    }

    private static void requireOperands(LinkedStack<Double> values, int count, String operator) {
        if (values.size() < count) {
            throw new IllegalArgumentException("operator " + operator + " is missing an operand");
        }
    }

    private static void require(boolean condition, String problem, int position) {
        if (!condition) {
            throw new IllegalArgumentException(problem + " at position " + position);
        }
    }

    private static void record(StringBuilder table, String token, LinkedStack<String> operators,
            SinglyLinkedList<String> output) {
        if (table == null) {
            return;
        }
        StringBuilder stack = new StringBuilder();
        LinkedStack<String> spare = new LinkedStack<>();
        while (!operators.isEmpty()) {
            spare.push(operators.pop());
            stack.append(spare.peek()).append(' ');
        }
        while (!spare.isEmpty()) {
            operators.push(spare.pop());
        }
        table.append(row(token, stack.toString(), spaced(output)));
    }

    private static String row(String token, String stack, String output) {
        return (String.format("%-8s| %-18s| %s", token, stack, output)).stripTrailing() + "\n";
    }

    private static String spaced(SinglyLinkedList<String> tokens) {
        StringBuilder text = new StringBuilder();
        for (String token : tokens) {
            text.append(text.length() == 0 ? "" : " ").append(token);
        }
        return text.toString();
    }
}
