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
        // State exit = new State(State.EPSILON);
        // State start = new State('a', exit, null);
        // NFAFragment fragment = new NFAFragment(start, exit);
        // State b = new State('b');
        // NFAFragment sA = new NFAFragment(a, new State(State.EPSILON));
        // NFAFragment sB = new NFAFragment(b, new State(State.EPSILON));
        // NFAFragment ab =  NFAFragment.concatenate(sA,sB);
        // assertEquals(sB.start, sA.exit.out1);
        // assertEquals(State.EPSILON, sA.exit.symbol);
        // assertEquals(sA.start, ab.start);
        // assertEquals(sB.exit, ab.exit);
    }
}
