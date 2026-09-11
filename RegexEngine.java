import java.util.List;
import java.util.Stack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

public class RegexEngine {
  public static void main(String[] args) {

    Boolean isVerbose = Arrays.asList(args).contains("-v");

    // Get regex expression

  }
}

class State {
  public static final char EPSILON = '\u03F5'; // ϵ

  public char symbol; // It is either character to match or EPSILON
  public State out1; // Outgoing transition 1
  public State out2; // Outgoing transition 2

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

class NFAFragment {
  public State start;
  public State exit;

  public NFAFragment(State start, State exit) {
    this.start = start;
    this.exit = exit;
  }

  public static NFAFragment symbol(char c) {
    State exit = new State(State.EPSILON);
    State start = new State(c, exit, null);
    NFAFragment fragment = new NFAFragment(start, exit);
    return fragment;
  }

  public static NFAFragment concatenate(NFAFragment a, NFAFragment b) {
    a.exit.out1 = b.start;
    a.exit.symbol = State.EPSILON;
    
    NFAFragment fragment = new NFAFragment(a.start, b.exit);
    return fragment;
  }

  public static NFAFragment star(NFAFragment a) {
    State f = new State(State.EPSILON);
    a.exit.out2 = a.start;
    a.exit.out1 = f;
    State q = new State(State.EPSILON, a.start, f);
    NFAFragment fragment = new NFAFragment(q, f);
    return fragment;
  }

  public static NFAFragment union(NFAFragment a, NFAFragment b) {
    State f = new State(State.EPSILON);
    a.exit = f;
    a.exit.symbol = State.EPSILON;
    b.exit = f;
    b.exit.symbol = State.EPSILON;
    State q = new State(State.EPSILON, a.start, b.start);
    NFAFragment fragment = new NFAFragment(q, f);
    return fragment;
  }

  public static NFAFragment plus(NFAFragment a) {
    return concatenate(a, star(a));
  }
}

class Parser {
  private static final HashMap<Character, Integer> PRECEDENCE = new HashMap<>();
  static  {
    PRECEDENCE.put('*', 3);
    PRECEDENCE.put('+', 3);
    PRECEDENCE.put('.', 2);
    PRECEDENCE.put('|', 1);
  }

  public Parser() {
  }

  public static boolean hasHigherOrEqualPrecedence(Character op1, Character op2) {
    return PRECEDENCE.getOrDefault(op1, 0) >= PRECEDENCE.getOrDefault(op2, 0);
  }
  
  public static String regexToPostfix(String regex) {
    String regexWithConcats = insertConcat(regex);

    StringBuilder out = new StringBuilder();
    Stack<Character> operatorQueue = new Stack<>();

    for (int i = 0; i < regexWithConcats.length(); i++) {
      char currentChar = regexWithConcats.charAt(i);

      if (isSymbol(currentChar)) {
        out.append(currentChar);
      } else {
        if (!operatorQueue.isEmpty()) {
          char lastOp = operatorQueue.peek();
          if (hasHigherOrEqualPrecedence(currentChar, lastOp)) {
            while (!operatorQueue.isEmpty()) {
              out.append(operatorQueue.pop());
              out.append(currentChar);
            }
          }
        } else {
          operatorQueue.add(currentChar);
        }
      }
    }

    while (!operatorQueue.isEmpty()) {
      out.append(operatorQueue.pop());
    }

    return out.toString();
  }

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

  private static boolean endsOperand(char c) {
    return isSymbol(c) || c == ')' || c == '*' || c == '+';
  }

  private static boolean startsOperand(char c) {
    return isSymbol(c) || c == '(';
  }

  public static boolean isSymbol(Character c) {
    if (c == null) {
      return false;
    }

    return c != '*' && c != '.' && c != '|' && c != '('
        && c != ')' && c != '+';
  }
}