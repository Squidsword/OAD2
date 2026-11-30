package squidsword.oad2.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * Hypothesis tests for chance-based GameTests. A full run makes 14 of these assertions: Undying, Bonus Ore, Harvest and vein sizes on each
 * loader, and six in the JUnit suite. The budget is still split 16 ways, which keeps it conservative. They split a 0.1% false alarm budget. Seeds are fixed unless the GameTest server gets
 * -Doad2.seed=random, which draws a fresh one, printed on failure. -Doad2.seed=<seed> replays one. Vein sizes follow the world's salt.
 */
final class GameTestStats {

    /** Two-sided normal critical value for 0.001 / 16. */
    private static final double Z_CRITICAL = 4.0032;
    /** One-sided normal critical value for 0.001 / 16, for chi-square's upper tail. */
    private static final double Z_UPPER = 3.8361;

    private final GameTestHelper helper;
    private final long seed = seed();
    private final SplittableRandom random = new SplittableRandom(seed);

    GameTestStats(GameTestHelper helper) {
        this.helper = helper;
    }

    private static long seed() {
        String seed = System.getProperty("oad2.seed", "0");
        return seed.equals("random") ? new SplittableRandom().nextLong() : Long.parseLong(seed);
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
