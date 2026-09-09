import static org.junit.Assert.assertEquals;

import java.util.HashSet;
import java.util.List;

import org.junit.Test;

public class Parser_Test {
    // @Test 
    // public void regexToPostFix_concatenation() {
    //     String regex = "ab";
    //     NFAFragment output = regexToPostFix(regex);
    //     assertEquals('a', output.start.symbol);
    //     assertEquals('b', output.start.out1.symbol);
    // }

    // @Test
    // public void applyExpilicitConcatenationSymbols_symbolsApplied() {
    //     String regex = "ab";
    //     String expected = "a.b";
    //     assertEquals(expected, applyExpilicitConcatenationSymbols(regex));
    // }

    @Test 
    public void initSymbols_initialisesCorrectly() {
        String regex = "ab*c|s";
        Parser parser = new Parser(regex);
        HashSet<Character> expected = new HashSet<>(List.of('a', 'b', 'c', 's'));
        parser.initSymbols(regex);
        HashSet<Character> result = parser.symbols;
        assertEquals(expected, result);
    }
}
