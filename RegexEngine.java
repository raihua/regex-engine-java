import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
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
}

class Parser {
  HashSet<Character> symbols;
  String regex;


  public Parser(String regex) {
    this.regex = regex;
    this.symbols = new HashSet<Character>();
  }

  public void initSymbols(String regex) {
    for (char c: regex.toCharArray()) {
      if (isSymbol(c)) {
        symbols.add(c);
      }
    }
  }
  
  // public static NFAFragment regexToPostFix() {
    
  // }

  public static String insertConcat(String regex) {
    StringBuilder output = new StringBuilder();

    Character previous = null;
    for (int i = 0; i < regex.length(); i++) {
      char currentCharacter = regex.charAt(i);

      if (previous != null && isSymbol(currentCharacter)) {
        if (isSymbol(previous)) {
          output.append('.');
        } else if (previous == ')') {
          output.append('.');
        } else if (previous == '*' || previous == '+') {
          output.append('.');
        }
      } else if (previous != null && !isSymbol(currentCharacter)) {
        if (!isSymbol(currentCharacter)) {
          if (!isSymbol(previous)) {
            output.append('.');
          }
          if (isSymbol(previous)) {
            if (currentCharacter == '(') {
              output.append('.');
            }
          }
        }
      }

      output.append(currentCharacter);
      previous = currentCharacter;
    }
    return output.toString();
  }

  public static boolean isSymbol(Character c) {
    if (c == null) {
      return false;
    }

    return c != '*' && c != '.' && c != '|' && c != '('
      && c != ')' && c != '+';
  }
}