# NFA Regex Engine

A small regular expression engine written from scratch in Java, without using `java.util.regex`. It compiles a pattern into an epsilon-NFA (ε-NFA) and simulates it to decide whether each line of input matches.

Because it tracks every possible state at once instead of backtracking, patterns such as `(a|a)*b` don't cause exponential slowdowns.

## Example

The first line you type is the pattern. Each line after `ready` is tested against it, and the whole line must match.

```text
$ java RegexEngine
a(b|c)*d+
ready
ad
true
abcbdd
true
abc
false
```

Press `Ctrl+C` to quit.

## Supported syntax

| Syntax | Meaning | Example | Matches |
| --- | --- | --- | --- |
| `ab` | Concatenation | `ab` | `ab` |
| `a\|b` | Alternation | `a\|b` | `a`, `b` |
| `a*` | Zero or more | `a*` | empty line, `a`, `aaa` |
| `a+` | One or more | `a+` | `a`, `aaa` |
| `( )` | Grouping, can be nested | `((a\|b)c)*` | `ac`, `acbc` |

Precedence, highest first: `*` and `+`, then concatenation, then `|`. Any other character, including a space, is matched literally.

## Getting started

You need a JDK (tested on Java 21). There is no build tool and nothing to install.

```bash
javac RegexEngine.java
java RegexEngine
```

Add `-v` to print the ε-NFA's transition table before matching:

```text
$ java RegexEngine -v
ab*|c+
        ϵ       a       c       b
>q1     q2q3
q2      q8
q3      q4
q4      q5q3
q5      q6q3
q6      *q7
*q7
q8      q9
q9      q11q10
q10     q12
q11     *q7
q12     q11q10

ready
```

`>` marks the start state and `*` marks the accepting state. A cell such as `q2q3` means both states are reachable.

## How it works

```text
pattern → explicit concatenation → postfix → ε-NFA → simulation → true / false
ab*|c     a.b*|c                   ab*.c|
```

1. **Insert concatenation.** `Parser.insertConcat` makes implicit concatenation explicit by adding a `.` operator.
2. **Convert to postfix.** `Parser.regexToPostfix` uses the shunting-yard algorithm to resolve precedence and brackets.
3. **Build the ε-NFA.** `Parser.constructNfa` joins small NFA fragments using Thompson's construction. Each state has at most two outgoing transitions.
4. **Simulate.** `NFAConverter.matches` keeps the set of all active states, moves them forward one character at a time and follows ε-transitions with `epsilonClosure`. The input matches if the accepting state is active at the end.

## Tests

The JUnit 4 tests cover the parser, fragment construction, ε-closure and matching. The JARs are included in the repository.

```bash
javac -cp ".:junit-4.13.2.jar" *.java
java -cp ".:junit-4.13.2.jar:hamcrest-core-1.3.jar" org.junit.runner.JUnitCore \
  Enfa_Test NFAConverter_Test NFAFragment_Test Parser_Test State_Test
```

On Windows, replace each `:` in the classpath with `;`.

## Limitations

- No `?`, character classes, anchors, `{n,m}` or escape sequences, so operators can't be matched literally.
- Invalid patterns aren't reported clearly. An empty pattern or `*a` throws an exception, and an unclosed bracket is accepted.
- Ending the input (`Ctrl+D`) throws an exception instead of exiting cleanly.
- The per-character `true`/`false` trace printed by `-v` doesn't yet show whether the input so far is accepted.

## About

Built by [Peter Trinh](https://github.com/raihua) as a university project for Event Driven Computing at Adelaide University, 2026.
