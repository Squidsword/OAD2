package squidsword.oad2.research;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResearchDiscoveryTest {

    private static final double EPSILON = 1e-9;

    @Test
    void rarityFollowsTheDocumentedCurve() {
        assertEquals(8, ResearchDiscovery.rarity(0), EPSILON);
        assertEquals(7.5, ResearchDiscovery.rarity(4), EPSILON);
        assertEquals(7, ResearchDiscovery.rarity(8), EPSILON);
        assertEquals(6, ResearchDiscovery.rarity(16), EPSILON);
        assertEquals(3, ResearchDiscovery.rarity(128), EPSILON);
        assertEquals(2, ResearchDiscovery.rarity(256), EPSILON);
        assertEquals(Math.sqrt(2), ResearchDiscovery.rarity(512), EPSILON);
        assertEquals(Math.sqrt(2), ResearchDiscovery.rarity(100_000), EPSILON);
    }

    @Test
    void rarityNeverRisesAsYouMine() {
        for (int mined = 0; mined < 1024; mined++) {
            assertTrue(ResearchDiscovery.rarity(mined + 1) <= ResearchDiscovery.rarity(mined), "rarity rose at " + mined);
        }
    }

    @Test
    void maxVeinSizeStepsFromFourToEight() {
        assertEquals(4, ResearchDiscovery.maxVeinSize(31));
        assertEquals(5, ResearchDiscovery.maxVeinSize(32));
        assertEquals(6, ResearchDiscovery.maxVeinSize(64));
        assertEquals(7, ResearchDiscovery.maxVeinSize(128));
        assertEquals(8, ResearchDiscovery.maxVeinSize(256));
        assertEquals(8, ResearchDiscovery.maxVeinSize(100_000));
    }
}
