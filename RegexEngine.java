import java.util.Stack;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * A program that parses a basic regular expression from standard input to
 * generate an epsilon non deterministic finite automata then evaluates
 * further input against that.
 */
public class RegexEngine {
  public static void main(String[] args) {
    boolean isVerbose = Arrays.asList(args).contains("-v");
    Scanner sc = new Scanner(System.in);

    // Construct the e-Nfa
    String chosenRegex = sc.nextLine();
    NFAFragment constructedNFA = Parser.constructNfa(chosenRegex);
    Enfa enfaCopy = new Enfa(constructedNFA);

    if (isVerbose) {
      System.out.println(enfaCopy);
    }

    System.out.println("ready");

    // Flush to get rid of new line character
    System.out.flush();

    while (true) {
      try {
        while (sc.hasNextLine()) {
          // Get and match with user input
          String testInput = sc.nextLine();
          NFAConverter.matches(constructedNFA, testInput, isVerbose);
        }
      } finally {
        sc.close();
      }
    }
  }

  /**
   * Enfa stores and represents the NFA
   */
  static class Enfa {
    NFAFragment nfa;
    Map<State, String> states;
    LinkedHashSet<Character> symbols;
    Map<State, Map<Character, Set<State>>> transitionTable;

    public Enfa(NFAFragment nfa) {
      this.nfa = nfa;
      this.symbols = NFAConverter.getSymbols(nfa);
      this.states = new LinkedHashMap<>();

      // Build state label keys for states
      int i = 1;
      for (State s : NFAConverter.getStates(nfa)) {
        if (s == nfa.start) {
          this.states.put(s, ">q" + i++);
        } else if (s == nfa.exit) {
          this.states.put(s, "*q" + i++);
        } else {
          this.states.put(s, "q" + i++);
        }
      }

      this.transitionTable = initTransitionTable();
    }

    /** {@return the nfa's transition table.} */
    private Map<State, Map<Character, Set<State>>> initTransitionTable() {
      Map<State, Map<Character, Set<State>>> table = new LinkedHashMap<>();

      for (State s : states.keySet()) {
        Map<Character, Set<State>> row = new LinkedHashMap<>();

        // Create a row of character c as key and it's transitions as value
        for (char c : symbols) {
          row.put(c, s.getTransitions(c));
        }

        table.put(s, row);
      }

      return table;
    }

    /** (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
      StringBuilder output = new StringBuilder();

      // Append empty space for symbol first row
      output.append(String.format("%-8s", " "));

      // Build each symbol for first row of input
      for (char c : symbols) {
        String symbolLabel = String.format("%-8s", c);
        output.append(symbolLabel);
      }

      output.append('\n');

      // Print the state label followed by it's transitions
      for (State s : transitionTable.keySet()) {
        String stateLabel = String.format("%-8s", states.get(s));
        output.append(stateLabel);

        for (char c : symbols) {
          Set<State> sTransitions = s.getTransitions(c);

          // Build the set of transititions possible at character c
          for (State sOut : sTransitions) {
            StringBuilder sOutSet = new StringBuilder();
            String nextStateLabel = String.format("%s", states.get(sOut));
            sOutSet.append(nextStateLabel);
            output.append(sOutSet.toString());
          }
        }
        output.append('\n');
      }

      return output.toString();
    }
  }

  /** Utility class for performing algorithms on NFA fragments. */
  static class NFAConverter {
    /**
     * {@return the set of all reachable states from state s
     * via epsilon transitions.}
     */
    public static Set<State> epsilonClosure(State state) {
      Set<State> closure = new HashSet<>();
      Deque<State> stack = new ArrayDeque<>();

      stack.push(state);
      closure.add(state);

      while (!stack.isEmpty()) {
        State current = stack.pop();

        // Only epsilon states have outgoing edges that consume no input.
        // If current consumes input, skip.
        if (current.symbol != State.EPSILON) {
          continue;
        }

        for (State neighbour : new State[] { current.out1, current.out2 }) {
          if (neighbour != null && closure.add(neighbour)) {
            stack.push(neighbour);
          }
        }
      }

      return closure;
    }

    /** {@return all states of eNfa.} */
    public static LinkedHashSet<State> getStates(NFAFragment eNfa) {
      LinkedHashSet<State> visited = new LinkedHashSet<>();
      Deque<State> queue = new ArrayDeque<>();

      visited.add(eNfa.start);
      queue.push(eNfa.start);

      while (!queue.isEmpty()) {
        State current = queue.pop();

        for (State neighbour : new State[] { current.out1, current.out2 }) {
          if (neighbour != null && !visited.contains(neighbour)) {
            visited.add(neighbour);
            queue.push(neighbour);
          }
        }
      }

      return visited;
    }

    /**
     * {@return the list of symbols of the eNfa.} 
     */
    public static LinkedHashSet<Character> getSymbols(NFAFragment eNfa) {
      Set<State> visited = new HashSet<>();
      Deque<State> queue = new ArrayDeque<>();
      LinkedHashSet<Character> symbols = new LinkedHashSet<>();

      visited.add(eNfa.start);
      symbols.add(eNfa.start.symbol);
      queue.push(eNfa.start);

      while (!queue.isEmpty()) {
        State current = queue.pop();

        for (State neighbour : new State[] { current.out1, current.out2 }) {
          if (neighbour != null && !visited.contains(neighbour)) {
            symbols.add(neighbour.symbol);
            visited.add(neighbour);
            queue.push(neighbour);
          }
        }
      }

      return symbols;
    }

    /**
     * {@return true if input is accepted by the given epsilon NFA.}
     * 
     * @param eNfa an epsilon nfa to compare inputs to.
     * @param input the test input to verify against nfa
     * @param verbose sets whether additional verbose prints should fire.
     */
    public static boolean matches(NFAFragment eNfa, String input, boolean verbose) {
      Set<State> current = epsilonClosure(eNfa.start);
      StringBuilder verboseOutput = new StringBuilder();

      for (char c : input.toCharArray()) {
        Set<State> next = new HashSet<>();

        for (State s : current) {
          // Epsilon states consume no input and were expanded by the closure.
          if (s.symbol == State.EPSILON || s.symbol != c) {
            continue;
          }

          for (State out : new State[] { s.out1, s.out2 }) {
            if (out != null) {
              next.addAll(epsilonClosure(out));

              if (verbose) {
                verboseOutput.append(c);
                verboseOutput.append('\n');
                verboseOutput.append(out.symbol == c);
                verboseOutput.append('\n');
              }
            }
          }
        }

        if (next.isEmpty()) {
          System.out.println(false);
          return false;
        }

        current = next;
      }

      boolean result = current.contains(eNfa.exit);

      System.out.println(result);

      if (verbose) {
        System.out.println(verboseOutput.toString());
      }

      return result;
    }
  }

  /**
   * Represents a single NFA state containing a transition symbol and up to two
   * outgoing transitions.
   */
  static class State {
    public static final char EPSILON = '\u03F5'; // ϵ
    char symbol; // It is either a character to match or EPSILON
    State out1; // Outgoing transition 1
    State out2; // Outgoing transition 2

    public State(char symbol, State out1, State out2) {
      this.symbol = symbol;
      this.out1 = out1;
      this.out2 = out2;
    }

    public State(char symbol) {
      this.symbol = symbol;
      this.out1 = null;
      this.out2 = null;
    }

    public Set<State> getTransitions(char c) {
      Set<State> transitions = new HashSet<>();
      if (c == this.symbol) {
        if (out1 != null) {
          transitions.add(out1);
        }

        if (out2 != null) {
          transitions.add(out2);
        }
      }

      return transitions;
    }
  }

  /**
   * A sub graph of a NFA with a single entry and exit state.
   */
  static class NFAFragment {
    // The entry state of this NFA fragment.
    public State start;

    // The dangling exit state of this NFA fragment.
    public State exit;

    public NFAFragment(State start, State exit) {
      this.start = start;
      this.exit = exit;
    }

    /**
     * {@return character c as an NFA fragment.}
     */
    public static NFAFragment symbol(char c) {
      State exit = new State(State.EPSILON);
      State start = new State(c, exit, null);

      return new NFAFragment(start, exit);
    }

    /**
     * Concatenates two NFA fragments in sequential order.
     */
    public static NFAFragment concatenate(NFAFragment a, NFAFragment b) {
      a.exit.out1 = b.start;
      a.exit.symbol = State.EPSILON;

      return new NFAFragment(a.start, b.exit);
    }

    /**
     * {@return a new NFA fragment representing the Kleene star of the given
     * fragment.}
     */
    public static NFAFragment star(NFAFragment a) {
      State f = new State(State.EPSILON);
      a.exit.out2 = a.start;
      a.exit.out1 = f;
      State q = new State(State.EPSILON, a.start, f);

      return new NFAFragment(q, f);
    }

    /**
     * {@return a new NFA fragment representing the alternation (OR) of two
     * fragments.}
     */
    public static NFAFragment union(NFAFragment a, NFAFragment b) {
      State f = new State(State.EPSILON);
      a.exit.out1 = f;
      a.exit.symbol = State.EPSILON;
      b.exit.out1 = f;
      b.exit.symbol = State.EPSILON;
      State q = new State(State.EPSILON, a.start, b.start);

      return new NFAFragment(q, f);
    }

    /**
     * {@return a new NFA fragment representing the Kleene plus of the given
     * fragment.}
     */
    public static NFAFragment plus(NFAFragment a) {
      return concatenate(a, star(a));
    }
  }

  /**
   * Preprocesses regular expressions into postfix notation using the
   * shunting-yard algorithm.
   */
  static class Parser {
    // Operator precedence table.
    private static final HashMap<Character, Integer> PRECEDENCE = new HashMap<>();
    static {
      PRECEDENCE.put('*', 3);
      PRECEDENCE.put('+', 3);
      PRECEDENCE.put('.', 2);
      PRECEDENCE.put('|', 1);
    }

    /**
     * {@return true if op1 has higher or equal precedence than op2.}
     */
    private static boolean hasPrecedence(Character op1, Character op2) {
      int op1Precedence = PRECEDENCE.getOrDefault(op1, 0);
      int op2Precedence = PRECEDENCE.getOrDefault(op2, 0);

      return op1Precedence >= op2Precedence;
    }

    public static NFAFragment constructNfa(String regex) {
      String postFixRegex = regexToPostfix(regex);

      Deque<NFAFragment> stack = new ArrayDeque<NFAFragment>();

      for (char c : postFixRegex.toCharArray()) {
        NFAFragment a = null;
        NFAFragment b = null;

        switch (c) {
          case '*':
            b = stack.pop();
            NFAFragment bStar = NFAFragment.star(b);
            stack.push(bStar);
            break;
          case '+':
            b = stack.pop();
            NFAFragment bPlus = NFAFragment.plus(b);
            stack.push(bPlus);
            break;
          case '.':
            b = stack.pop();
            a = stack.pop();
            NFAFragment ab = NFAFragment.concatenate(a, b);
            stack.push(ab);
            break;
          case '|':
            b = stack.pop();
            a = stack.pop();
            NFAFragment aOrB = NFAFragment.union(a, b);
            stack.push(aOrB);
            break;
          default:
            stack.push(NFAFragment.symbol(c));
            break;
        }
      }

      NFAFragment completeFragment = stack.pop();

      return completeFragment;
    }

    /**
     * {@return the postfix representation of an implicitly concatenated regex.}
     */
    public static String regexToPostfix(String regex) {
      String regexWithConcats = insertConcat(regex);
      StringBuilder output = new StringBuilder();
      Stack<Character> operatorStack = new Stack<>();

      for (int i = 0; i < regexWithConcats.length(); i++) {
        char currentChar = regexWithConcats.charAt(i);

        if (isSymbol(currentChar)) {
          output.append(currentChar);
        } else if (currentChar == '(') {
          operatorStack.push(currentChar);
        } else if (currentChar == ')') {
          while (!operatorStack.isEmpty() && operatorStack.peek() != '(') {
            output.append(operatorStack.pop());
          }
          if (!operatorStack.isEmpty()) {
            operatorStack.pop(); // Discard matching '('
          }
        } else {
          // Handle operators (*, +, ., |)
          while (!operatorStack.isEmpty()
              && operatorStack.peek() != '('
              && hasPrecedence(operatorStack.peek(), currentChar)) {
            output.append(operatorStack.pop());
          }
          operatorStack.push(currentChar);
        }
      }

      while (!operatorStack.isEmpty()) {
        output.append(operatorStack.pop());
      }

      return output.toString();
    }

    /** {@return an explicitly concatenated regex.} */
    public static String insertConcat(String regex) {
      StringBuilder output = new StringBuilder();

      for (int i = 0; i < regex.length(); i++) {
        char current = regex.charAt(i);

        if (i > 0 && endsOperand(regex.charAt(i - 1)) && startsOperand(current)) {
          output.append('.');
        }

        output.append(current);
      }

      return output.toString();
    }

    /** {@return true if the character can mark the end of an operand.} */
    private static boolean endsOperand(char c) {
      return isSymbol(c) || c == ')' || c == '*' || c == '+';
    }

    /** {@return true if the character can mark the start of an operand.} */
    private static boolean startsOperand(char c) {
      return isSymbol(c) || c == '(';
    }

    /** {@return true if the character is a symbol.} */
    private static boolean isSymbol(Character c) {
      if (c == null) {
        return false;
      }

      return c != '*' && c != '.' && c != '|' && c != '('
          && c != ')' && c != '+';
    }
  }
}
