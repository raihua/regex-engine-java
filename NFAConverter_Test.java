import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.LinkedHashSet;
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

  @Test
  public void getSymbols_regex_1() {
    RegexEngine.NFAFragment a = RegexEngine.NFAFragment.symbol('a');
    RegexEngine.NFAFragment b = RegexEngine.NFAFragment.symbol('b');
    RegexEngine.NFAFragment c = RegexEngine.NFAFragment.symbol('c');
    RegexEngine.NFAFragment bStar = RegexEngine.NFAFragment.star(b);
    RegexEngine.NFAFragment abStar = RegexEngine.NFAFragment
        .concatenate(a, bStar);
    RegexEngine.NFAFragment cPlus = RegexEngine.NFAFragment.plus(c);

    //(ab)*|c+
    RegexEngine.NFAFragment unionABStarCPlus = RegexEngine.NFAFragment.union(
        abStar, cPlus);

    Set<Character> expected = Set.of(RegexEngine.State.EPSILON, 'a', 'b', 'c');
    LinkedHashSet<Character> actual = RegexEngine.NFAConverter.getSymbols(
        unionABStarCPlus);
    assertEquals(expected, actual);
  }

  @Test 
  public void matches_ab_true() {
    String regex = "ab";
    RegexEngine.NFAFragment ab = RegexEngine.Parser.constructNfa("ab");
    assertTrue(RegexEngine.NFAConverter.matches(ab, regex, false));
  }

  @Test 
  public void matches_ab_false() {
    String regex = "ab";
    RegexEngine.NFAFragment ab = RegexEngine.Parser.constructNfa("aba");
    assertFalse(RegexEngine.NFAConverter.matches(ab, regex, false));
  }

}
