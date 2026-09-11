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
    public void star_symbol() {
        NFAFragment inner = NFAFragment.symbol('a');
        State innerStart = inner.start;
        State innerExit = inner.exit;

        NFAFragment aStar = NFAFragment.star(inner);

        assertEquals(State.EPSILON, aStar.start.symbol);
        assertSame(innerStart, aStar.start.out1);
        assertSame(aStar.exit, aStar.start.out2);
        assertSame(innerStart, innerExit.out2);
        assertSame(innerStart, inner.exit.out2);
        assertSame(aStar.exit, innerExit.out1);
    }

    @Test 
    public void union_ab() {
        NFAFragment innerA = NFAFragment.symbol('a');
        State innerAStart = innerA.start;

        NFAFragment innerB = NFAFragment.symbol('b');
        State innerBStart = innerB.start;

        NFAFragment unionAB = NFAFragment.union(innerA, innerB);

        State unionABInnerAExit = unionAB.start.out1.out1.out1;
        State unionABInnerBExit = unionAB.start.out2.out1.out1;

        assertEquals(State.EPSILON, unionAB.start.symbol);
        assertSame(innerAStart, unionAB.start.out1);
        assertSame(innerBStart, unionAB.start.out2);
        assertSame(unionAB.exit, unionABInnerAExit);
        assertSame(unionAB.exit, unionABInnerBExit);
    }

    @Test
    public void plus_a() {
        NFAFragment a = NFAFragment.symbol('a');
        NFAFragment aPlus = NFAFragment.plus(a);
        assertEquals('a', aPlus.start.symbol);
        assertEquals(State.EPSILON, aPlus.start.out1.symbol);

        assertEquals(State.EPSILON, aPlus.start.out1.out1.symbol);
        assertEquals('a', aPlus.start.out1.out2.symbol);

        assertEquals(aPlus.exit, aPlus.start.out1.out1.out2);
        assertEquals(State.EPSILON, aPlus.start.out1.out1.out2.symbol);
    }
}
