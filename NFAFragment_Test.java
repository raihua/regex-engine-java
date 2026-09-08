import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class NFAFragment_Test {
    @Test 
    public void constructor_NFAFragmentCreated() {
        State start = new State('A', null, null);
        State accepting = new State('B', null, null);
        NFAFragment fragment = new NFAFragment(start, accepting);
        
        assertSame(start, fragment.start);
        assertSame(accepting, fragment.accepting);
    }

}
