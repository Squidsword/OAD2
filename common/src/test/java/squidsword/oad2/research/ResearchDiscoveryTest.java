package squidsword.oad2.research;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import squidsword.oad2.config.Oad2Config;

class ResearchDiscoveryTest {

    private static final double EPSILON = 1e-9;

    @Test
    void rarityFollowsTheDocumentedCurve() {
        assertEquals(8, ResearchDiscovery.rarity(0), EPSILON);
        assertEquals(2.8647, ResearchDiscovery.rarity(128), 1e-4);
        assertEquals(1.9622, ResearchDiscovery.rarity(256), 1e-4);
        assertEquals(Math.sqrt(2), ResearchDiscovery.rarity(512), EPSILON);
        assertEquals(Math.sqrt(2), ResearchDiscovery.rarity(100_000), EPSILON);
    }

    @Test
    void eachOreMinedBoostsSpawnChanceLessThanTheLast() {
        for (int mined = 1; mined < Oad2Config.MINED_CAP.get(); mined++) {
            double gain = 1 / ResearchDiscovery.rarity(mined + 1) - 1 / ResearchDiscovery.rarity(mined);
            double previous = 1 / ResearchDiscovery.rarity(mined) - 1 / ResearchDiscovery.rarity(mined - 1);
            assertTrue(gain < previous, "spawn chance gain grew at " + mined);
        }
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
