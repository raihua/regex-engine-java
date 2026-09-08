public class RegexEngine {
  public static void main(String[] args) {
    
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
  public NFAFragment start;
  public NFAFragment accepting;

  public NFAFragment(NFAFragment start, NFAFragment accepting) {
    this.start = start;
    this.accepting = accepting;
  }
}