package squidsword.oad2.veins;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import org.junit.jupiter.api.Test;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchDiscovery;

import java.util.Optional;

/** Draws vein numbers and checks each tier lands at 1 / (its rarity against diamond) per real diamond vein. */
class OreLanesTest {

    static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final Oad2Tier[] TIERS = Oad2Tier.values();
    /** Draws enough for the rarest tier to expect this many hits, which catches a 10% error in that tier alone about 95% of the time. */
    private static final int RAREST_HITS = 3000;

    @Test
    void fullResearchMatchesTheDesignDoc() {
        ResearchData research = research(512, 512, 512, 512, 512, 512);
        double root2 = Math.sqrt(2);
        assertShares(research, new double[]{root2, 2, 2 * root2, 4, 4 * root2, 8}, 1);
    }

    @Test
    void firstDiscoveryIsEightTimesRarerThanDiamond() {
        ResearchData research = ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE);
        double never = Double.POSITIVE_INFINITY;
        assertShares(research, new double[]{8, never, never, never, never, never}, 2);
    }

    @Test
    void mixedResearchMultipliesEachTiersRarity() {
        int[] mined = {4, 300, 128, 256, 512, 512};
        ResearchData research = research(mined);
        double[] rarity = new double[TIERS.length];
        double product = 1;
        for (int i = 0; i < TIERS.length; i++) {
            product *= ResearchDiscovery.rarity(mined[i]);
            rarity[i] = product;
        }
        assertShares(research, rarity, 3);
    }

    private static ResearchData research(int... mined) {
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : TIERS) {
            research = research.discover(tier).withMined(tier, mined[tier.ordinal()]);
        }
        return research;
    }

    private static void assertShares(ResearchData research, double[] rarityAgainstDiamond, long stream) {
        double rarest = 1;
        for (double rarity : rarityAgainstDiamond) {
            if (Double.isFinite(rarity)) {
                rarest = Math.max(rarest, rarity);
            }
        }
        int draws = (int) (RAREST_HITS * rarest * OreLanes.DENSITY);

        long[] observed = new long[TIERS.length + 1];
        RandomSource random = new XoroshiroRandomSource(Stats.SEED + stream);
        for (int i = 0; i < draws; i++) {
            double u = random.nextDouble();
            Optional<Oad2Tier> lane = OreLanes.lane(u);
            boolean ore = lane.isPresent() && OreLanes.covers(research, lane.get(), u);
            observed[ore ? lane.get().ordinal() : TIERS.length]++;
        }

        String[] names = new String[TIERS.length + 1];
        double[] expected = new double[TIERS.length + 1];
        double ores = 0;
        for (Oad2Tier tier : TIERS) {
            names[tier.ordinal()] = tier.id();
            expected[tier.ordinal()] = draws / rarityAgainstDiamond[tier.ordinal()] / OreLanes.DENSITY;
            ores += expected[tier.ordinal()];
        }
        names[TIERS.length] = "stone";
        expected[TIERS.length] = draws - ores;
        Stats.assertFits("Tier shares", names, observed, expected);
    }
}
