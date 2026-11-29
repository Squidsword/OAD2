package squidsword.oad2.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * Hypothesis tests for chance-based GameTests. {@link #TESTS} assertions split a 5% false alarm budget, so a correct build fails about
 * 1 run in 20. Every test draws a fresh seed, printed on failure. Pass -Doad2.seed=<seed> to the GameTest server to replay one.
 */
final class GameTestStats {

    /** Undying, Bountiful, Bonus Ore, Harvest and vein sizes, plus one spare slot that keeps the budget conservative. */
    static final int TESTS = 6;
    /** Two-sided normal critical value for 0.05 / TESTS. */
    private static final double Z_CRITICAL = 2.6383;
    /** One-sided normal critical value for 0.05 / TESTS, for chi-square's upper tail. */
    private static final double Z_UPPER = 2.3940;

    private final GameTestHelper helper;
    private final long seed = Long.getLong("oad2.seed", new SplittableRandom().nextLong());
    private final SplittableRandom random = new SplittableRandom(seed);

    GameTestStats(GameTestHelper helper) {
        this.helper = helper;
    }

    long nextSeed() {
        return random.nextLong();
    }

    /** Normal approximation to a two-sided binomial test, fine at the thousands of trials these tests use. */
    void assertBinomial(String label, int successes, int trials, double p) {
        double expected = trials * p;
        double z = (successes - expected) / Math.sqrt(trials * p * (1 - p));
        helper.assertTrue(Math.abs(z) < Z_CRITICAL, String.format("%s: %d of %d, expected %.1f, z = %.2f. Replay with -Doad2.seed=%d",
                label, successes, trials, expected, z, seed));
    }

    /** Chi-square test that counts are spread evenly, with the Wilson-Hilferty normal approximation to its tail. */
    void assertUniform(String label, int[] counts) {
        double expected = Arrays.stream(counts).sum() / (double) counts.length;
        double chiSquare = Arrays.stream(counts).mapToDouble(count -> (count - expected) * (count - expected) / expected).sum();
        int df = counts.length - 1;
        double z = (Math.cbrt(chiSquare / df) - (1 - 2.0 / (9 * df))) / Math.sqrt(2.0 / (9 * df));
        helper.assertTrue(z < Z_UPPER, String.format("%s: %s, expected %.1f each, chi-square %.1f on %d df. Replay with -Doad2.seed=%d",
                label, Arrays.toString(counts), expected, chiSquare, df, seed));
    }
}
