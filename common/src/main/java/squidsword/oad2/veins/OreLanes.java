package squidsword.oad2.veins;

import squidsword.oad2.Oad2Tier;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchDiscovery;

import java.util.Optional;
import squidsword.oad2.config.Oad2Config;

/**
 * Each invisible vein draws a number in [0, 1). Every tier owns a fixed lane on that line, sized for its rarity at full research,
 * and research fills the lane from its left edge. Lanes never overlap, so researching one tier can't eat another, and filling a lane
 * only ever turns stone into ore.
 */
public final class OreLanes {

    private static final Oad2Tier[] TIERS = Oad2Tier.values();
    private static final double[] LANE_START = new double[TIERS.length];
    private static final double[] LANE_WIDTH = new double[TIERS.length];

    static {
        layOut();
    }

    /** Sizes every lane from the config, again whenever it changes. */
    public static void layOut() {
        double start = 0;
        for (Oad2Tier tier : TIERS) {
            double width = 1 / Math.pow(Oad2Config.MIN_RARITY.get(), tier.ordinal() + 1) / Oad2Config.ORE_DENSITY.get();
            LANE_START[tier.ordinal()] = start;
            LANE_WIDTH[tier.ordinal()] = width;
            start += width;
        }
    }

    /** The tier whose lane this number falls in, filled or not. Numbers past the last lane are always stone. */
    public static Optional<Oad2Tier> lane(double u) {
        for (Oad2Tier tier : TIERS) {
            if (u >= LANE_START[tier.ordinal()] && u < LANE_START[tier.ordinal()] + LANE_WIDTH[tier.ordinal()]) {
                return Optional.of(tier);
            }
        }
        return Optional.empty();
    }

    /** Whether this player's research fills the lane far enough to turn this number into ore. */
    public static boolean covers(ResearchData research, Oad2Tier tier, double u) {
        if (!research.isDiscovered(tier)) {
            return false;
        }
        return u - LANE_START[tier.ordinal()] < 1 / rarityAgainstDiamond(research, tier) / Oad2Config.ORE_DENSITY.get();
    }

    /** Every tier's Discovery up to this one multiplied together: how many times rarer than diamond this ore is. */
    public static double rarityAgainstDiamond(ResearchData research, Oad2Tier tier) {
        double rarity = 1;
        for (Oad2Tier step : TIERS) {
            rarity *= ResearchDiscovery.rarity(research.mined(step));
            if (step == tier) {
                break;
            }
        }
        return rarity;
    }
}
