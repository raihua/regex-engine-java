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
}

class NFAFragment {
  public State start;
  public State accepting;

  public NFAFragment(State start, State accepting) {
    this.start = start;
    this.accepting = accepting;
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
    for (char symbol: regex.toCharArray()) {
      if (symbol != '*' && symbol != '.' && symbol != '|' && symbol != '('
        && symbol != ')' && symbol != '+'
      ) {
        symbols.add(symbol);
      }
    }
  }
  
  // public static NFAFragment regexToPostFix() {
    
  // }

  // public static String applyExpilicitConcatenationSymbols(String regex) {
  //   StringBuilder output = new StringBuilder();

  //   for (char symbol: regex.toCharArray()) {
      
  //   }
  // }
}