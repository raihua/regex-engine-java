import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Set;
import org.junit.Test;

public class NFAConverter_Test {
  @Test
  public void epsilonClosure_unionStart_reachesBothBranches() {
    RegexEngine.NFAFragment a = RegexEngine.NFAFragment.symbol('a');
    RegexEngine.NFAFragment b = RegexEngine.NFAFragment.symbol('b');
    RegexEngine.NFAFragment ab = RegexEngine.NFAFragment.union(a, b);

    assertEquals(
        Set.of(ab.start, a.start, b.start),
        RegexEngine.NFAConverter.epsilonClosure(ab.start));
  }

  @Test
  public void epsilonClosure_symbolState_isNotExpanded() {
    RegexEngine.NFAFragment a = RegexEngine.NFAFragment.symbol('a');

    // A character edge costs input, so the closure stops at the start state.
    assertEquals(Set.of(a.start), RegexEngine.NFAConverter.epsilonClosure(a.start));
  }

  @Test
  public void epsilonClosure_star() {
    RegexEngine.NFAFragment star = RegexEngine.NFAFragment.star(
        RegexEngine.NFAFragment.symbol('a'));
    Set<RegexEngine.State> expected = Set.of(star.start, star.start.out1, star.exit);

    assertEquals(expected, RegexEngine.NFAConverter.epsilonClosure(star.start));
  }
}
