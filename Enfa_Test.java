import org.junit.Test;

public class Enfa_Test {
    @Test 
    public void eNfa_constructor() {
        RegexEngine.NFAFragment ab = RegexEngine.Parser.constructNfa("ab");
        RegexEngine.Enfa enfa = new RegexEngine.Enfa(ab);
        String output = enfa.toString();
    }

}
