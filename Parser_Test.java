import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class Parser_Test {
    @Test 
    public void regexToPostFix_1() {
        String regex = "a.b*|c";
        String expected = "ab*.c|";
        String actual = RegexEngine.Parser.regexToPostfix(regex);
        assertEquals(expected, actual);
    }

    // @Test
    // public void applyExpilicitConcatenationSymbols_symbolsApplied() {
    //     String regex = "ab";
    //     String expected = "a.b";
    //     assertEquals(expected, applyExpilicitConcatenationSymbols(regex));
    // }

    // @Test 
    // public void initSymbols_initialisesCorrectly() {
    //     String regex = "ab*c|s";
    //     Parser parser = new Parser(regex);
    //     HashSet<Character> expected = new HashSet<>(List.of('a', 'b', 'c', 's'));
    //     parser.initSymbols(regex);
    //     HashSet<Character> result = parser.symbols;
    //     assertEquals(expected, result);
    // }

    @Test
    public void insertConcatChar_1() {
        String regex = "ab";
        String expected = "a.b";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_2() {
        String regex = "(a|b)c";
        String expected = "(a|b).c";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_3() {
        String regex = "a*b";
        String expected = "a*.b";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_4() {
        String regex = "a+b";
        String expected = "a+.b";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_5() {
        String regex = "a(b|c)";
        String expected = "a.(b|c)";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_6() {
        String regex = "(a|b)(c|d)";
        String expected = "(a|b).(c|d)";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_7() {
        String regex = "a*(b|c)";
        String expected = "a*.(b|c)";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_8() {
        String regex = "a+(b|c)";
        String expected = "a+.(b|c)";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test 
    public void insertConcatChar_9() {
        String regex = "(a|b)*";
        String expected = "(a|b)*";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test 
    public void insertConcatChar_10() {
        String regex = "a|(b)";
        String expected = "a|(b)";
        String actual = RegexEngine.Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }
}
