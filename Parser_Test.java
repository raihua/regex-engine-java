import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class Parser_Test {
    @Test 
    public void regexToPostFix_concatenation() {
        String regex = "ab";
        NFAFragment output = regexToPostFix(regex);
        assertEquals('a', output.start.symbol);
        assertEquals('b', output.start.out1.symbol);
    }
}
