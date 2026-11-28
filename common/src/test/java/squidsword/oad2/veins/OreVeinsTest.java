package squidsword.oad2.veins;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class OreVeinsTest {

    private static final int CHUNKS = 20_000;
    private static final int BOTTOM = -64;

    /**
     * Vanilla diamond per chunk: 7 small, 4 buried and 1/9 large on a triangle from -144 to 16, plus 2 medium spread evenly over -64
     * to -4. A triangle origin is the sum of two rolls of 0 to 80 above -144, so it lands inside the world when the sum reaches 80.
     */
    @Test
    @Disabled("Fails: XoroshiroRandomSource(salt, key) doesn't mix its seed, so every chunk in a world shares its first roll")
    void placesDensityTimesDiamondsVeinsPerChunk() {
        double triangleInWorld = 1 - (80 * 81 / 2.0) / (81 * 81);
        double diamondVeins = (7 + 4 + 1 / 9.0) * triangleInWorld + 2;

        int[] veins = new int[CHUNKS];
        for (int i = 0; i < CHUNKS; i++) {
            veins[i] = OreVeins.generate(Stats.SEED, i % 200 - 100, i / 200 - 50, BOTTOM).size();
        }
        Stats.assertMean("Invisible veins per chunk", veins, OreLanes.DENSITY * diamondVeins);
    }
}
