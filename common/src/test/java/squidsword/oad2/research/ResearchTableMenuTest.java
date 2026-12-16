package squidsword.oad2.research;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import squidsword.oad2.McBootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResearchTableMenuTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    /** A consume click doubles in worth after 60 held ticks, then 58 more, then 56, so each doubling comes sooner. */
    @Test
    void consumeBatchDoublesFasterTheLongerItsHeld() {
        assertEquals(1, ResearchTableMenu.consumeBatch(59, 0));
        assertEquals(2, ResearchTableMenu.consumeBatch(60, 0));
        assertEquals(2, ResearchTableMenu.consumeBatch(117, 0));
        assertEquals(4, ResearchTableMenu.consumeBatch(118, 0));
        assertEquals(8, ResearchTableMenu.consumeBatch(174, 0));
    }

    /** The count stops at the largest int instead of wrapping negative. */
    @Test
    void consumeBatchStopsAtTheLargestCount() {
        assertEquals(5, ResearchTableMenu.consumeBatch(10_000, Integer.MAX_VALUE - 5));
        assertEquals(0, ResearchTableMenu.consumeBatch(10_000, Integer.MAX_VALUE));
    }
}
