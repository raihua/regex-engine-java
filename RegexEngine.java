import java.util.HashMap;

public class RegexEngine {
  public static void main(String[] args) {
    
  }

  class StateNode {
    boolean isStart;
    boolean isAccepting;
    String value;
    HashMap<String, StateNode> transitionTable;

    public StateNode(boolean isStart, boolean isAccepting, String value) {
      this.isStart = isStart;
      this.isAccepting = isAccepting;
      this.value = value;
      this.transitionTable = new HashMap<>();
    }

    public void addNextState(String input, StateNode nextStateNode) {
      this.transitionTable.put(input, nextStateNode);
    }

    public StateNode transitionToNext(String input) {
      return this.transitionTable.get(input);
    }
  }

  class FiniteStateMachine {
    StateNode start;
    Boolean isAccepted;
    String regex;

    public FiniteStateMachine() {
    

    }
  }
}
