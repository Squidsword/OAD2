package squidsword.oad2.veins;

import org.apache.commons.statistics.distribution.ChiSquaredDistribution;
import org.apache.commons.statistics.distribution.NormalDistribution;

import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Hypothesis tests for the Monte Carlo suite. A full run makes {@link #TESTS} statistical assertions, six here and five GameTest ones on
 * each loader, which split a 0.1% false alarm budget. {@link #SEED} is fixed unless -Doad2.seed=random draws a fresh one, printed on failure.
 */
final class Stats {

    static final int TESTS = 16;
    static final double ALPHA = 0.001 / TESTS;
    static final long SEED = seed();

    private Stats() {
    }

    private static long seed() {
        String seed = System.getProperty("oad2.seed", "0");
        return seed.equals("random") ? new SplittableRandom().nextLong() : Long.parseLong(seed);
    }

    /** Chi-square goodness of fit. Cells expected to be empty must be empty, and are left out of the statistic. */
    static void assertFits(String label, String[] names, long[] observed, double[] expected) {
        StringBuilder table = new StringBuilder();
        double statistic = 0;
        int cells = 0;
        for (int i = 0; i < observed.length; i++) {
            table.append(String.format("%n  %-14s observed %9d  expected %12.1f", names[i], observed[i], expected[i]));
            if (expected[i] == 0) {
                assertEquals(0, observed[i], label + ": " + names[i] + " should never appear" + replay() + table);
                continue;
            }
            statistic += (observed[i] - expected[i]) * (observed[i] - expected[i]) / expected[i];
            cells++;
        }
        double p = ChiSquaredDistribution.of(cells - 1).survivalProbability(statistic);
        assertTrue(p > ALPHA, String.format("%s: chi-square %.1f, p = %.2g < %.2g%s%s", label, statistic, p, ALPHA, replay(), table));
    }

    /** Two-sided z-test that a sample's mean matches the expected mean. */
    static void assertMean(String label, double[] sample, double expected) {
        double mean = 0;
        for (double value : sample) {
            mean += value;
        }
        mean /= sample.length;
        double variance = 0;
        for (double value : sample) {
            variance += (value - mean) * (value - mean);
        }
        variance /= sample.length - 1;
        double z = (mean - expected) / Math.sqrt(variance / sample.length);
        double p = 2 * NormalDistribution.of(0, 1).survivalProbability(Math.abs(z));
        assertTrue(p > ALPHA, String.format("%s: mean %.4f, expected %.4f, z = %.2f, p = %.2g < %.2g%s", label, mean, expected, z, p, ALPHA, replay()));
    }

    private static String replay() {
        return ". Replay with -Doad2.seed=" + SEED;
    }
}
