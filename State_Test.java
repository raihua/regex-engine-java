import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class State_Test {
    @Test
    public void constructor_SymbolSet() {
        State state = new State('A', null, null);
        assertEquals('A', state.symbol);
        assertNull(state.out1);
        assertNull(state.out2);
    }

    @Test 
    public void constructor_Out1AndOut2Set() {
        State out1 = new State('B', null, null);
        State out2 = new State('C', null, null);
        State state = new State('A', out1, out2);

        assertSame(out1, state.out1);
        assertSame(out2, state.out2);
    }

    @Test
    public void constructor_SymbolIsEpsilon() {
        State state = new State(State.EPSILON, null, null);
        assertEquals(State.EPSILON, state.symbol);
    }
}
