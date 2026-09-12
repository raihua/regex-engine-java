import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;


import org.junit.Test;

public class NFAFragment_Test {
    @Test 
    public void constructor_NFAFragmentCreated() {
        RegexEngine.State start = new RegexEngine.State('A', null, null);
        RegexEngine.State accepting = new RegexEngine.State('B', null, null);
        RegexEngine.NFAFragment fragment = new RegexEngine.NFAFragment(start, accepting);
        
        assertSame(start, fragment.start);
        assertSame(accepting, fragment.exit);
    }

    @Test 
    public void symbol_Created() {
        RegexEngine.NFAFragment symbol = RegexEngine.NFAFragment.symbol('a');
        assertEquals('a', symbol.start.symbol);
        assertEquals(RegexEngine.State.EPSILON, symbol.exit.symbol);
        assertSame(symbol.exit, symbol.start.out1);
    }

    @Test 
    public void concatenate_twoNFAFragments() {
        RegexEngine.NFAFragment sA = RegexEngine.NFAFragment.symbol('a');
        RegexEngine.NFAFragment sB = RegexEngine.NFAFragment.symbol('b');
        RegexEngine.NFAFragment ab =  RegexEngine.NFAFragment.concatenate(sA,sB);
        assertEquals(sB.start, sA.exit.out1);
        assertEquals(RegexEngine.State.EPSILON, sA.exit.symbol);
        assertEquals(sA.start, ab.start);
        assertEquals(sB.exit, ab.exit);
    }

    @Test
    public void star_symbol() {
        RegexEngine.NFAFragment inner = RegexEngine.NFAFragment.symbol('a');
        RegexEngine.State innerStart = inner.start;
        RegexEngine.State innerExit = inner.exit;

        RegexEngine.NFAFragment aStar = RegexEngine.NFAFragment.star(inner);

        assertEquals(RegexEngine.State.EPSILON, aStar.start.symbol);
        assertSame(innerStart, aStar.start.out1);
        assertSame(aStar.exit, aStar.start.out2);
        assertSame(innerStart, innerExit.out2);
        assertSame(innerStart, inner.exit.out2);
        assertSame(aStar.exit, innerExit.out1);
    }

    @Test 
    public void union_ab() {
        RegexEngine.NFAFragment innerA = RegexEngine.NFAFragment.symbol('a');
        RegexEngine.State innerAStart = innerA.start;

        RegexEngine.NFAFragment innerB = RegexEngine.NFAFragment.symbol('b');
        RegexEngine.State innerBStart = innerB.start;

        RegexEngine.NFAFragment unionAB = RegexEngine.NFAFragment.union(innerA, innerB);

        RegexEngine.State unionABInnerAExit = unionAB.start.out1.out1.out1;
        RegexEngine.State unionABInnerBExit = unionAB.start.out2.out1.out1;

        assertEquals(RegexEngine.State.EPSILON, unionAB.start.symbol);
        assertSame(innerAStart, unionAB.start.out1);
        assertSame(innerBStart, unionAB.start.out2);
        assertSame(unionAB.exit, unionABInnerAExit);
        assertSame(unionAB.exit, unionABInnerBExit);
    }

    @Test
    public void plus_a() {
        RegexEngine.NFAFragment a = RegexEngine.NFAFragment.symbol('a');
        RegexEngine.NFAFragment aPlus = RegexEngine.NFAFragment.plus(a);
        assertEquals('a', aPlus.start.symbol);
        assertEquals(RegexEngine.State.EPSILON, aPlus.start.out1.symbol);

        assertEquals(RegexEngine.State.EPSILON, aPlus.start.out1.out1.symbol);
        assertEquals('a', aPlus.start.out1.out2.symbol);

        assertEquals(aPlus.exit, aPlus.start.out1.out1.out2);
        assertEquals(RegexEngine.State.EPSILON, aPlus.start.out1.out1.out2.symbol);
    }
}
