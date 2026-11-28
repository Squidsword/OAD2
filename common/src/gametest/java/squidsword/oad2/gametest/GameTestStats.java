package squidsword.oad2.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

import java.util.SplittableRandom;

/**
 * Hypothesis tests for chance-based GameTests. {@link #TESTS} assertions split a 5% false alarm budget, so a correct build fails about
 * 1 run in 20. Every test draws a fresh seed, printed on failure. Pass -Doad2.seed=<seed> to the GameTest server to replay one.
 */
final class GameTestStats {

    /** Skyward, Undying, Bountiful, Yield and mob loot. */
    static final int TESTS = 5;
    /** Two-sided normal critical value for 0.05 / TESTS. */
    private static final double Z_CRITICAL = 2.5758;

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
}
