[Home](../README.md) | [Linked List](LINKED_LIST.md) | [Sorting](SORTING.md) | **[ Stack ]** | [Queue](QUEUE.md) | [Tree](TREE.md) | [Graph](GRAPH.md) | [Technical Report](TECHNICAL_REPORT.md)

---

# Stack

`algodat.stack`

A stack interface, a linked implementation, and an expression engine that shows what a stack is good for.

## Overview

| Type | Role |
|---|---|
| `Stack<T>` | Interface (ADT) |
| `LinkedStack<T>` | Unbounded implementation that composes a `SinglyLinkedList<T>` |
| `InfixToPostfix` | Tokenizer, infix-to-postfix conversion, step-by-step trace and evaluator |

## API Reference

### Stack&lt;T&gt;, implemented by LinkedStack&lt;T&gt;

| Signature | Description |
|---|---|
| `void push(T value)` | Places a value on top |
| `T pop()` | Removes and returns the top value |
| `T peek()` | Reads the top value |
| `int size()` | Number of values |
| `boolean isEmpty()` | Whether nothing is stored |
| `void clear()` | Removes everything |
| `void printStack()` | Prints from top to bottom |

### InfixToPostfix (static methods)

| Signature | Description |
|---|---|
| `SinglyLinkedList<String> tokenize(String infix)` | Splits and validates an expression |
| `String toPostfix(String infix)` | Converts to space-separated postfix |
| `String trace(String infix)` | Table of token, stack and output for every step |
| `double evaluatePostfix(String postfix)` | Evaluates a postfix expression |
| `double evaluate(String infix)` | Converts and evaluates |
| `int precedence(String operator)` | Binding strength, 1 to 4 |

## Time and Space Complexity

| Operation | Time | Space |
|---|---|---|
| push, pop, peek | O(1) | O(1) |
| Stored elements |  | O(n) |
| tokenize, toPostfix, evaluate | O(n) for n tokens | O(n) |
| trace | O(n²), because it prints the state at each step | O(n²) |

**Expression rules.** Decimal numbers, variable names, `+ - * / % ^`, parentheses and unary minus. `^` is right-associative. Unary minus is written `~` in postfix and binds looser than `^`, so `-2 ^ 2` is `-4`. Malformed input throws `IllegalArgumentException` with the position of the problem; division by zero throws `ArithmeticException`.

## Usage Example

```java
import algodat.stack.InfixToPostfix;
import algodat.stack.LinkedStack;
import algodat.stack.Stack;

Stack<String> pages = new LinkedStack<>();
pages.push("home");
pages.push("profile");
String back = pages.pop();                                 // "profile"

String postfix = InfixToPostfix.toPostfix("(a + b) * -c"); // "a b + c ~ *"
double power = InfixToPostfix.evaluate("2 ^ 3 ^ 2");       // 512.0
System.out.print(InfixToPostfix.trace("8 - 3 * 2"));       // one row per token
```

## Run the Demo

```
java -cp out algodat.demo.StackDemo
```

Compile first; see [Quick Start](../README.md#quick-start).

---

[Prev: Sorting](SORTING.md) | [Home](../README.md) | [Next: Queue](QUEUE.md)
