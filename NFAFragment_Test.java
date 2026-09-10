import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;


import org.junit.Test;

public class NFAFragment_Test {
    @Test 
    public void constructor_NFAFragmentCreated() {
        State start = new State('A', null, null);
        State accepting = new State('B', null, null);
        NFAFragment fragment = new NFAFragment(start, accepting);
        
        assertSame(start, fragment.start);
        assertSame(accepting, fragment.exit);
    }

    @Test 
    public void symbol_Created() {
        NFAFragment symbol = NFAFragment.symbol('a');
        assertEquals('a', symbol.start.symbol);
        assertEquals(State.EPSILON, symbol.exit.symbol);
        assertSame(symbol.exit, symbol.start.out1);
    }

    @Test 
    public void concatenate_twoNFAFragments() {
        NFAFragment sA = NFAFragment.symbol('a');
        NFAFragment sB = NFAFragment.symbol('b');
        NFAFragment ab =  NFAFragment.concatenate(sA,sB);
        assertEquals(sB.start, sA.exit.out1);
        assertEquals(State.EPSILON, sA.exit.symbol);
        assertEquals(sA.start, ab.start);
        assertEquals(sB.exit, ab.exit);
    }

    @Test
    public void insertConcatChar_1() {
        String regex = "ab";
        String expected = "a.b";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_2() {
        String regex = "(a|b)c";
        String expected = "(a|b).c";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_3() {
        String regex = "a*b";
        String expected = "a*.b";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_4() {
        String regex = "a+b";
        String expected = "a+.b";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_5() {
        String regex = "a(b|c)";
        String expected = "a.(b|c)";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_6() {
        String regex = "(a|b)(c|d)";
        String expected = "(a|b).(c|d)";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_7() {
        String regex = "a*(b|c)";
        String expected = "a*.(b|c)";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test
    public void insertConcatChar_8() {
        String regex = "a+(b|c)";
        String expected = "a+.(b|c)";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test 
    public void insertConcatChar_9() {
        String regex = "(a|b)*";
        String expected = "(a|b)*";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }

    @Test 
    public void insertConcatChar_10() {
        String regex = "a|(b)";
        String expected = "a|(b)";
        String actual = Parser.insertConcat(regex);
        assertEquals(expected, actual);
    }
}
