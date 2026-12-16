package squidsword.oad2.veins;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import squidsword.oad2.config.Oad2Config;

/**
 * Vanilla diamond per chunk: 7 small, 4 buried and 1/9 large on a triangle from -144 to 16, plus 2 medium spread evenly over -64 to -4.
 * A triangle origin is the sum of two rolls of 0 to 80 above -144, so it lands inside the world when the sum reaches 80.
 */
class OreVeinsTest {

    private static final int CHUNKS = 20_000;
    private static final int BOTTOM = -64;
    private static final double TRIANGLE_IN_WORLD = 1 - (80 * 81 / 2.0) / (81 * 81);

    @Test
    void placesDensityTimesDiamondsVeinsPerChunk() {
        double diamondVeins = (7 + 4 + 1 / 9.0) * TRIANGLE_IN_WORLD + 2;
        Stats.assertMean("Invisible veins per chunk", perChunk(1, List::size), Oad2Config.ORE_DENSITY.get() * diamondVeins);
    }

    /** Vanilla's air discard: 0.5 for small and medium, 0.7 for large, 1 for buried. */
    @Test
    void caveWallsKeepDiamondsShareOfVeins() {
        double diamondCaveVeins = (7 * 0.5 + 4 * 0 + 1 / 9.0 * 0.3) * TRIANGLE_IN_WORLD + 2 * 0.5;
        ToDoubleFunction<List<OreVeins.Vein>> kept = veins -> veins.stream().mapToDouble(vein -> 1 - vein.airDiscard()).sum();
        Stats.assertMean("Veins kept on cave walls per chunk", perChunk(2, kept), Oad2Config.ORE_DENSITY.get() * diamondCaveVeins);
    }

    /** Veins are never saved, so the same salt and chunk must always lay out the same veins, and another salt a different layout. */
    @Test
    void layoutIsAPureFunctionOfSaltAndChunk() {
        assertEquals(OreVeins.generate(Stats.SEED, 3, -7, BOTTOM), OreVeins.generate(Stats.SEED, 3, -7, BOTTOM));
        assertNotEquals(OreVeins.generate(Stats.SEED, 3, -7, BOTTOM), OreVeins.generate(Stats.SEED + 1, 3, -7, BOTTOM));
        assertNotEquals(OreVeins.generate(Stats.SEED, 3, -7, BOTTOM), OreVeins.generate(Stats.SEED, -7, 3, BOTTOM));
    }

    private static double[] perChunk(long stream, ToDoubleFunction<List<OreVeins.Vein>> measure) {
        double[] sample = new double[CHUNKS];
        for (int i = 0; i < CHUNKS; i++) {
            sample[i] = measure.applyAsDouble(OreVeins.generate(Stats.SEED + stream, i % 200 - 100, i / 200 - 50, BOTTOM));
        }
        return sample;
    }
}
