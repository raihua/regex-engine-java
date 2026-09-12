import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class State_Test {
    @Test
    public void constructor_SymbolSet() {
        RegexEngine.State state = new RegexEngine.State('A', null, null);
        assertEquals('A', state.symbol);
        assertNull(state.out1);
        assertNull(state.out2);
    }

    @Test 
    public void constructor_Out1AndOut2Set() {
        RegexEngine.State out1 = new RegexEngine.State('B', null, null);
        RegexEngine.State out2 = new RegexEngine.State('C', null, null);
        RegexEngine.State state = new RegexEngine.State('A', out1, out2);

        assertSame(out1, state.out1);
        assertSame(out2, state.out2);
    }

    @Test
    public void constructor_SymbolIsEpsilon() {
        RegexEngine.State state = new RegexEngine.State(RegexEngine.State.EPSILON, null, null);
        assertEquals(RegexEngine.State.EPSILON, state.symbol);
    }
}
