import java.util.Stack;
import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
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

    String chosenRegex = sc.nextLine();
    // TODO: constructed nfa from chosen regex
    System.out.println("ready");

    while (true) {
      // User regex input
      String regex = sc.nextLine();

      // TODO: Validate regex against constructed nfa
      // boolean isRegexAccepted = validateRegex(nfa, regex);
      System.out.println("true"); // isRegexAccepted
    }
  }

  /** Utility class for performing algorithms on NFA fragments. */
  static class NFAConverter {
    /** 
     * {@return the set of all reachable states from state s 
     * via epsilon transitions.} 
     * */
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

        for (State neighbour : new State[] {current.out1, current.out2}) {
          if (neighbour != null && closure.add(neighbour)) {
            stack.push(neighbour);
          }
        }
      }

      return closure;
    }

    public static void nfaToDfa(NFAFragment eNfa) {
      Set<State> startStates = epsilonClosure(eNfa.start);
      Set<State> acceptStates = Set.of(eNfa.exit);

    }

    public static Set<State> getStates(NFAFragment eNfa) {
      Set<State> visited = new HashSet<>();
      Deque<State> queue = new ArrayDeque<>();

      visited.add(eNfa.start);
      queue.push(eNfa.start);

      while (!queue.isEmpty()) {
        State current = queue.pop();

        for (State neighbour : new State[] {current.out1, current.out2}) {
          if (neighbour != null && !visited.contains(neighbour)) {
            visited.add(neighbour);
            queue.push(neighbour);
          }
        }
      }

      return visited;
    }
    
    public static Set<Character> getSymbols(NFAFragment eNfa) {
      Set<State> visited = new HashSet<>();
      Deque<State> queue = new ArrayDeque<>();
      Set<Character> symbols = new HashSet<>();

      visited.add(eNfa.start);
      symbols.add(eNfa.start.symbol);
      queue.push(eNfa.start);

      while (!queue.isEmpty()) {
        State current = queue.pop();

        for (State neighbour : new State[] {current.out1, current.out2}) {
          if (neighbour != null && !visited.contains(neighbour)) {
            symbols.add(neighbour.symbol);
            visited.add(neighbour);
            queue.push(neighbour);
          }
        }
      }

      return symbols;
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
      
      for (char c: postFixRegex.toCharArray()) {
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
